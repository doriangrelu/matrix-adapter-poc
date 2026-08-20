package fr.poc.chat.bff.infrastructure.push;

import fr.poc.chat.bff.domain.model.ChatMessageView;
import fr.poc.chat.bff.domain.port.ChatPushPort;
import fr.poc.chat.bff.presentation.ws.dto.ChatMessagePayload;
import org.springframework.messaging.simp.SimpMessagingTemplate;

/**
 * Pushes messages to the browsers over the STOMP broker of the BFF.
 */
public class SimpMessagingChatPush implements ChatPushPort {

    /** Destination the browsers subscribe to. */
    public static final String BROWSER_TOPIC = "/topic/chat";

    private final SimpMessagingTemplate messagingTemplate;

    /**
     * @param messagingTemplate the STOMP broker serving the browsers
     */
    public SimpMessagingChatPush(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Broadcast to everyone: the POC has a single, shared conversation.
     */
    @Override
    public void broadcast(ChatMessageView message) {
        messagingTemplate.convertAndSend(BROWSER_TOPIC, ChatMessagePayload.from(message));
    }
}
