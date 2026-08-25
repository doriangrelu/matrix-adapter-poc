package fr.poc.chat.bff.presentation.ws;

import fr.poc.chat.bff.application.usecase.SendChatMessageUseCase;
import fr.poc.chat.bff.presentation.ws.dto.SendMessageRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.handler.annotation.MessageExceptionHandler;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.stereotype.Controller;

import java.security.Principal;

/**
 * Driving adapter for the STOMP frames coming from the browsers.
 *
 * <p>The frame names the conversation, never the author: the author is the principal Spring
 * Security attached to the session, and whether that user may post in that conversation is settled
 * further down by Matrix.
 */
@Controller
public class ChatStompController {

    private static final Logger LOGGER = LoggerFactory.getLogger(ChatStompController.class);

    private final SendChatMessageUseCase sendChatMessage;

    /**
     * @param sendChatMessage forwards the message to the chat backend
     */
    public ChatStompController(SendChatMessageUseCase sendChatMessage) {
        this.sendChatMessage = sendChatMessage;
    }

    /**
     * Handles {@code /app/chat.send}.
     *
     * <p>Returns nothing on purpose: the message reaches every member's browser, sender included,
     * through the event stream once Matrix has stored it.
     *
     * @param request   the conversation and the text typed by the user
     * @param principal the authenticated author
     */
    @MessageMapping("/chat.send")
    public void send(@Payload SendMessageRequest request, Principal principal) {
        sendChatMessage.handle(principal.getName(), request.roomId(), request.body());
    }

    /**
     * Reports a rejected frame to its sender alone, on {@code /user/queue/errors}.
     *
     * @param exception what went wrong
     * @return the message shown to that user
     */
    @MessageExceptionHandler
    @SendToUser("/queue/errors")
    public String onError(Exception exception) {
        LOGGER.warn("Rejected chat frame: {}", exception.getMessage());
        return exception.getMessage();
    }
}
