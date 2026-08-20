package fr.poc.chat.adapter.infrastructure.messaging;

import fr.poc.chat.adapter.domain.model.ChatMessage;
import fr.poc.chat.adapter.domain.port.ChatEventPublisherPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;

/**
 * Broadcasts the messages read from the homeserver on the STOMP topic consumed by the BFF.
 */
public class StompChatEventPublisher implements ChatEventPublisherPort {

    /** Destination the BFF subscribes to. A single topic is enough: the POC has one conversation. */
    public static final String MESSAGES_TOPIC = "/topic/messages";

    private static final Logger LOGGER = LoggerFactory.getLogger(StompChatEventPublisher.class);

    private final SimpMessagingTemplate messagingTemplate;

    /**
     * @param messagingTemplate the STOMP broker of the adapter
     */
    public StompChatEventPublisher(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @Override
    public void publish(ChatMessage message) {
        LOGGER.debug("Relaying event {} from {}", message.eventId(), message.sender().value());
        messagingTemplate.convertAndSend(MESSAGES_TOPIC, ChatMessagePayload.from(message));
    }
}
