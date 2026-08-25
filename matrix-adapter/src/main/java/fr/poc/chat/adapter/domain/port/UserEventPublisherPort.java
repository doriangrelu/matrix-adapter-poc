package fr.poc.chat.adapter.domain.port;

import fr.poc.chat.adapter.domain.model.UserChatEvent;

/**
 * Driven port broadcasting to the subscribers of the adapter the messages read back from the
 * homeserver.
 *
 * <p>Publishing happens only once Matrix has accepted, stored and returned an event, so what
 * subscribers receive is never optimistic.
 */
public interface UserEventPublisherPort {

    /**
     * Emits an event towards the consumers of the adapter stream.
     *
     * @param event the message and the user it is destined to
     */
    void publish(UserChatEvent event);
}
