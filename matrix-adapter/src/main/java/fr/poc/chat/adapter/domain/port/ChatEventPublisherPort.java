package fr.poc.chat.adapter.domain.port;

import fr.poc.chat.adapter.domain.model.ChatMessage;

/**
 * Driven port broadcasting to the subscribers of the adapter the messages read back from the
 * homeserver.
 *
 * <p>Publishing happens only once the homeserver has accepted and stored an event, so what
 * subscribers receive is never optimistic.
 */
public interface ChatEventPublisherPort {

    /**
     * Broadcasts a deciphered message.
     *
     * @param message the message to fan out
     */
    void publish(ChatMessage message);
}
