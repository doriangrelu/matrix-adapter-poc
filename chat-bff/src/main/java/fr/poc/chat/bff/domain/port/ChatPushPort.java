package fr.poc.chat.bff.domain.port;

import fr.poc.chat.bff.domain.model.ChatMessageView;

/**
 * Driven port: pushes a message to the connected browsers.
 */
public interface ChatPushPort {

    /**
     * Fans a message out to every connected browser.
     *
     * @param message the message the backend confirmed
     */
    void broadcast(ChatMessageView message);
}
