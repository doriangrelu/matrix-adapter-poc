package fr.poc.chat.bff.presentation.web;

import fr.poc.chat.bff.application.usecase.LoadWorkspaceUseCase;
import fr.poc.chat.bff.application.usecase.OpenConversationUseCase;
import fr.poc.chat.bff.domain.model.ChatRoomView;
import fr.poc.chat.bff.presentation.web.dto.MessageLine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.util.Arrays;
import java.util.List;

/**
 * Sert les pages Thymeleaf. Rien d'autre que de la présentation n'a lieu ici : l'état de la page
 * provient d'un unique use case, et les deux formulaires en délèguent un autre.
 */
@Controller
public class ChatPageController {

    private static final Logger LOGGER = LoggerFactory.getLogger(ChatPageController.class);

    private final LoadWorkspaceUseCase loadWorkspace;
    private final OpenConversationUseCase openConversation;

    /**
     * @param loadWorkspace    rassemble tout ce qu'affiche la page de chat
     * @param openConversation crée les conversations et émet les invitations
     */
    public ChatPageController(LoadWorkspaceUseCase loadWorkspace, OpenConversationUseCase openConversation) {
        this.loadWorkspace = loadWorkspace;
        this.openConversation = openConversation;
    }

    /**
     * {@code GET /login} — rend le formulaire auquel Spring Security soumet la connexion.
     *
     * @return la vue de connexion
     */
    @GetMapping("/login")
    public String login() {
        return "login";
    }

    /**
     * {@code GET /} et {@code GET /chat} — rend les conversations de l'utilisateur authentifié.
     *
     * <p>Un backend pas encore prêt n'est pas une erreur pour cette page : elle s'affiche vide avec
     * un avertissement, et le client STOMP du navigateur la remplit dès que les messages arrivent.
     *
     * @param principal l'utilisateur authentifié, garanti par la chaîne de sécurité
     * @param roomId    la conversation à ouvrir, ou {@code null} pour prendre la première
     * @param model     le modèle confié à Thymeleaf
     * @return la vue de chat
     */
    @GetMapping({"/", "/chat"})
    public String chat(Principal principal,
                       @RequestParam(name = "room", required = false) String roomId,
                       Model model) {
        String currentUser = principal.getName();
        model.addAttribute("currentUser", currentUser);
        try {
            LoadWorkspaceUseCase.Workspace workspace = loadWorkspace.handle(currentUser, roomId);
            model.addAttribute("rooms", workspace.rooms());
            model.addAttribute("selected", workspace.selected());
            model.addAttribute("messages", workspace.messages().stream()
                    .map(message -> MessageLine.from(message, currentUser))
                    .toList());
        } catch (RuntimeException exception) {
            // Matrix peut être encore en cours de provisionnement, ou le lien viser un salon quitté.
            LOGGER.warn("Workspace not available: {}", exception.getMessage());
            model.addAttribute("rooms", List.<ChatRoomView>of());
            model.addAttribute("selected", null);
            model.addAttribute("messages", List.<MessageLine>of());
            model.addAttribute("warning", "Conversations indisponibles pour le moment : "
                    + exception.getMessage());
        }
        return "chat";
    }

    /**
     * {@code POST /rooms} — crée une conversation et l'ouvre.
     *
     * @param principal  le créateur authentifié
     * @param name       le nom affiché de la conversation
     * @param invitees   les noms d'utilisateurs à inviter, séparés par des virgules, éventuellement vide
     * @param attributes porte le message d'erreur au travers de la redirection
     * @return une redirection vers la conversation nouvellement créée
     */
    @PostMapping("/rooms")
    public String createRoom(Principal principal,
                             @RequestParam String name,
                             @RequestParam(required = false) String invitees,
                             RedirectAttributes attributes) {
        try {
            ChatRoomView room = openConversation.create(principal.getName(), name, split(invitees));
            return "redirect:/chat?room=" + URLEncoder.encode(room.id(), StandardCharsets.UTF_8);
        } catch (RuntimeException exception) {
            LOGGER.warn("Room creation refused: {}", exception.getMessage());
            attributes.addFlashAttribute("warning", "Création impossible : " + exception.getMessage());
            return "redirect:/chat";
        }
    }

    /**
     * {@code POST /rooms/invite} — fait entrer un utilisateur dans une conversation existante.
     *
     * @param principal  celui qui invite, authentifié
     * @param roomId     la conversation dans laquelle inviter
     * @param invitee    le nom d'utilisateur invité
     * @param attributes porte le message d'erreur au travers de la redirection
     * @return une redirection vers la même conversation
     */
    @PostMapping("/rooms/invite")
    public String invite(Principal principal,
                         @RequestParam("room") String roomId,
                         @RequestParam("user") String invitee,
                         RedirectAttributes attributes) {
        try {
            openConversation.invite(principal.getName(), roomId, invitee);
        } catch (RuntimeException exception) {
            LOGGER.warn("Invitation refused: {}", exception.getMessage());
            attributes.addFlashAttribute("warning", "Invitation impossible : " + exception.getMessage());
        }
        return "redirect:/chat?room=" + URLEncoder.encode(roomId, StandardCharsets.UTF_8);
    }

    private List<String> split(String commaSeparated) {
        if (commaSeparated == null || commaSeparated.isBlank()) {
            return List.of();
        }
        return Arrays.stream(commaSeparated.split(","))
                .map(String::strip)
                .filter(value -> !value.isEmpty())
                .toList();
    }
}