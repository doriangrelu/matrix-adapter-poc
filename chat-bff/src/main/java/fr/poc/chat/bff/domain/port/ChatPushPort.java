package fr.poc.chat.bff.domain.port;

import fr.poc.chat.bff.domain.model.ChatMessageView;

/**
 * Driven port: pushes a message to one user's browsers.
 *
 * <p>Addressing a user rather than a room is what keeps multi-room simple. The backend already
 * decided who is entitled to a message, so there is no room-level fan-out to compute here, and a
 * browser needs a single subscription whatever its number of conversations.
 */
public interface ChatPushPort {

    /**
     * @param recipient the user name to deliver to
     * @param message   the message the backend confirmed
     */
    void pushToUser(String recipient, ChatMessageView message);
}
