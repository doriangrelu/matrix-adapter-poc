package fr.poc.chat.bff.infrastructure.push;

import fr.poc.chat.bff.domain.model.ChatMessageView;
import fr.poc.chat.bff.domain.port.ChatPushPort;
import fr.poc.chat.bff.presentation.ws.dto.ChatMessagePayload;
import org.springframework.messaging.simp.SimpMessagingTemplate;

/**
 * Pushes messages to the browsers of one user over the STOMP broker of the BFF.
 *
 * <p>Delivery goes through Spring's user destinations: the message is written to
 * {@code /user/queue/messages}, which Spring resolves to the sessions of that user alone. No
 * per-room topic, and therefore no per-room subscription to authorize — a browser subscribes once
 * and receives every conversation it is entitled to.
 */
public class SimpMessagingChatPush implements ChatPushPort {

    /** Destination the browsers subscribe to, resolved per user by Spring. */
    public static final String USER_MESSAGES_QUEUE = "/queue/messages";

    private final SimpMessagingTemplate messagingTemplate;

    /**
     * @param messagingTemplate the STOMP broker serving the browsers
     */
    public SimpMessagingChatPush(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @Override
    public void pushToUser(String recipient, ChatMessageView message) {
        messagingTemplate.convertAndSendToUser(recipient, USER_MESSAGES_QUEUE,
                ChatMessagePayload.from(message));
    }
}
