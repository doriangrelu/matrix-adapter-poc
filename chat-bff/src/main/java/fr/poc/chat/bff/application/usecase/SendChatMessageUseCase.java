package fr.poc.chat.bff.application.usecase;

import fr.poc.chat.bff.application.service.UserRoomsService;
import fr.poc.chat.bff.domain.exception.ChatBackendUnavailableException;
import fr.poc.chat.bff.domain.exception.RoomNotFoundException;
import fr.poc.chat.bff.domain.model.ChatMessageView;
import fr.poc.chat.bff.domain.port.ChatBackendPort;

/**
 * Forwards what an authenticated user typed to the chat backend, in one of their conversations.
 *
 * <p>Nothing is echoed to the browsers from here: the message comes back through the event stream
 * once Matrix has stored it, which guarantees that what is displayed is really what was persisted.
 */
public class SendChatMessageUseCase {

    private final ChatBackendPort backend;
    private final UserRoomsService userRooms;

    /**
     * @param backend   the chat backend to publish to
     * @param userRooms checks the conversation belongs to the user
     */
    public SendChatMessageUseCase(ChatBackendPort backend, UserRoomsService userRooms) {
        this.backend = backend;
        this.userRooms = userRooms;
    }

    /**
     * @param chatUser the authenticated author, taken from the session and never from the payload
     * @param roomId   the conversation to publish in
     * @param body     the text typed by the user; surrounding whitespace is trimmed
     * @return the acknowledged message
     * @throws IllegalArgumentException        if the body is blank
     * @throws RoomNotFoundException           if the conversation is not one of the user's
     * @throws ChatBackendUnavailableException if the backend is unreachable
     */
    public ChatMessageView handle(String chatUser, String roomId, String body) {
        if (body == null || body.isBlank()) {
            throw new IllegalArgumentException("An empty message cannot be sent");
        }
        userRooms.select(userRooms.roomsOf(chatUser), roomId);
        return backend.send(chatUser, roomId, body.strip());
    }
}
