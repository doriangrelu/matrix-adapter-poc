package fr.poc.chat.bff.domain.port;

import fr.poc.chat.bff.domain.exception.ChatBackendUnavailableException;
import fr.poc.chat.bff.domain.model.ChatMessageView;
import fr.poc.chat.bff.domain.model.ChatRoomView;

import java.util.List;

/**
 * Driven port: the chat capabilities the BFF delegates to the adapter micro-service.
 *
 * <p>Nothing in this interface mentions Matrix, HTTP or encryption. Swapping the adapter for
 * another chat backend is a matter of writing another implementation.
 */
public interface ChatBackendPort {

    /**
     * @param chatUser the authenticated user the call is made for
     * @return the conversations that user has joined, ordered by name
     * @throws ChatBackendUnavailableException if the backend is unreachable
     */
    List<ChatRoomView> rooms(String chatUser);

    /**
     * Creates an encrypted conversation and invites its first members.
     *
     * @param chatUser the authenticated creator
     * @param name     display name of the conversation
     * @param invitees user names to invite, possibly empty
     * @return the created conversation
     * @throws ChatBackendUnavailableException if the creation fails
     */
    ChatRoomView createRoom(String chatUser, String name, List<String> invitees);

    /**
     * Invites a user into an existing conversation.
     *
     * @param chatUser the authenticated inviter
     * @param roomId   the conversation to invite into
     * @param invitee  the user name being invited
     * @throws ChatBackendUnavailableException if the invitation fails
     */
    void invite(String chatUser, String roomId, String invitee);

    /**
     * Loads the latest messages of one conversation.
     *
     * @param chatUser the authenticated user the call is made for
     * @param roomId   the conversation to read
     * @param limit    the maximum number of messages to return
     * @return the messages in clear text, oldest first
     * @throws ChatBackendUnavailableException if the history cannot be read
     */
    List<ChatMessageView> history(String chatUser, String roomId, int limit);

    /**
     * Publishes a message authored by the given user.
     *
     * @param chatUser the authenticated author
     * @param roomId   the conversation to publish in
     * @param body     the clear text to publish
     * @return the acknowledged message; browsers are updated by the event stream, not by this value
     * @throws ChatBackendUnavailableException if the message cannot be delivered
     */
    ChatMessageView send(String chatUser, String roomId, String body);
}
