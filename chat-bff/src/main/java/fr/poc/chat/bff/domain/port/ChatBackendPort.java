package fr.poc.chat.bff.domain.port;

import fr.poc.chat.bff.domain.exception.ChatBackendUnavailableException;
import fr.poc.chat.bff.domain.model.ChatMessageView;
import fr.poc.chat.bff.domain.model.ChatRoom;

import java.util.List;

/**
 * Driven port: the chat capabilities the BFF delegates to the adapter micro-service.
 *
 * <p>Nothing in this interface mentions Matrix, HTTP or encryption. Swapping the adapter for
 * another chat backend is a matter of writing another implementation.
 */
public interface ChatBackendPort {

    /**
     * @return the conversation the POC is about
     * @throws ChatBackendUnavailableException if the backend is unreachable or not provisioned yet
     */
    ChatRoom defaultRoom();

    /**
     * Loads the latest messages, as the given user is allowed to see them.
     *
     * @param chatUser the authenticated user the call is made for
     * @param limit    the maximum number of messages to return
     * @return the messages in clear text, oldest first
     * @throws ChatBackendUnavailableException if the history cannot be read
     */
    List<ChatMessageView> history(String chatUser, int limit);

    /**
     * Publishes a message authored by the given user.
     *
     * @param chatUser the authenticated author
     * @param body     the clear text to publish
     * @return the acknowledged message; browsers are updated by the relay, not by this return value
     * @throws ChatBackendUnavailableException if the message cannot be delivered
     */
    ChatMessageView send(String chatUser, String body);
}
