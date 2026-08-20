package fr.poc.chat.bff.presentation.web;

import fr.poc.chat.bff.application.usecase.LoadConversationUseCase;
import fr.poc.chat.bff.presentation.web.dto.MessageLine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;
import java.util.List;

/**
 * Serves the Thymeleaf pages. Nothing but presentation happens here: the state of the page comes
 * from a single use case.
 */
@Controller
public class ChatPageController {

    private static final Logger LOGGER = LoggerFactory.getLogger(ChatPageController.class);

    private final LoadConversationUseCase loadConversation;

    /**
     * @param loadConversation gathers everything the chat page displays
     */
    public ChatPageController(LoadConversationUseCase loadConversation) {
        this.loadConversation = loadConversation;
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
     * {@code GET /} and {@code GET /chat} — renders the conversation of the authenticated user.
     *
     * <p>A backend that is not ready yet is not an error for this page: it renders empty with a
     * warning, and the browser's STOMP client fills it in as soon as messages start flowing. That
     * is what makes a cold {@code docker compose up} pleasant.
     *
     * @param principal the authenticated user, guaranteed by the security chain
     * @param model     the model handed over to Thymeleaf
     * @return the chat view
     */
    @GetMapping({"/", "/chat"})
    public String chat(Principal principal, Model model) {
        String currentUser = principal.getName();
        model.addAttribute("currentUser", currentUser);
        try {
            LoadConversationUseCase.Conversation conversation = loadConversation.handle(currentUser);
            model.addAttribute("roomId", conversation.room().id());
            model.addAttribute("messages", conversation.messages().stream()
                    .map(message -> MessageLine.from(message, currentUser))
                    .toList());
        } catch (RuntimeException exception) {
            // The homeserver may still be provisioning: the page stays usable and reconnects.
            LOGGER.warn("Conversation not available yet: {}", exception.getMessage());
            model.addAttribute("roomId", null);
            model.addAttribute("messages", List.<MessageLine>of());
            model.addAttribute("warning", "Le service de chat démarre encore, les messages arriveront sous peu.");
        }
        return "chat";
    }
}
