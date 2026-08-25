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
 * Serves the Thymeleaf pages. Nothing but presentation happens here: the state of the page comes
 * from a single use case, and the two forms delegate to another one.
 */
@Controller
public class ChatPageController {

    private static final Logger LOGGER = LoggerFactory.getLogger(ChatPageController.class);

    private final LoadWorkspaceUseCase loadWorkspace;
    private final OpenConversationUseCase openConversation;

    /**
     * @param loadWorkspace    gathers everything the chat page displays
     * @param openConversation creates conversations and issues invitations
     */
    public ChatPageController(LoadWorkspaceUseCase loadWorkspace, OpenConversationUseCase openConversation) {
        this.loadWorkspace = loadWorkspace;
        this.openConversation = openConversation;
    }

    /**
     * {@code GET /login} — renders the form Spring Security posts to.
     *
     * @return the login view
     */
    @GetMapping("/login")
    public String login() {
        return "login";
    }

    /**
     * {@code GET /} and {@code GET /chat} — renders the conversations of the authenticated user.
     *
     * <p>A backend that is not ready yet is not an error for this page: it renders empty with a
     * warning, and the browser's STOMP client fills it in as soon as messages start flowing.
     *
     * @param principal the authenticated user, guaranteed by the security chain
     * @param roomId    the conversation to open, or {@code null} to take the first one
     * @param model     the model handed over to Thymeleaf
     * @return the chat view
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
            // Matrix may still be provisioning, or the link may point at a room left since.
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
     * {@code POST /rooms} — creates a conversation and opens it.
     *
     * @param principal  the authenticated creator
     * @param name       display name of the conversation
     * @param invitees   comma separated user names to invite, may be empty
     * @param attributes carries the error message across the redirect
     * @return a redirect to the newly created conversation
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
     * {@code POST /rooms/invite} — brings a user into an existing conversation.
     *
     * @param principal  the authenticated inviter
     * @param roomId     the conversation to invite into
     * @param invitee    the user name being invited
     * @param attributes carries the error message across the redirect
     * @return a redirect to the same conversation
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
