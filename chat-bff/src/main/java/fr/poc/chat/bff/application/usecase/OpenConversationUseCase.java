package fr.poc.chat.bff.application.usecase;

import fr.poc.chat.bff.application.service.UserRoomsService;
import fr.poc.chat.bff.domain.exception.ChatBackendUnavailableException;
import fr.poc.chat.bff.domain.exception.RoomNotFoundException;
import fr.poc.chat.bff.domain.model.ChatRoomView;
import fr.poc.chat.bff.domain.port.ChatBackendPort;

import java.util.List;

/**
 * Opens a new conversation, or brings somebody into an existing one.
 *
 * <p>Both operations end up in Matrix, which owns the room and its membership; the BFF only
 * carries the intent.
 */
public class OpenConversationUseCase {

    private final ChatBackendPort backend;
    private final UserRoomsService userRooms;

    /**
     * @param backend   the chat backend that creates rooms and issues invitations
     * @param userRooms checks the conversation belongs to the user before inviting into it
     */
    public OpenConversationUseCase(ChatBackendPort backend, UserRoomsService userRooms) {
        this.backend = backend;
        this.userRooms = userRooms;
    }

    /**
     * @param chatUser the authenticated creator
     * @param name     display name of the conversation
     * @param invitees user names to invite, possibly empty
     * @return the created conversation
     * @throws IllegalArgumentException        if the name is blank
     * @throws ChatBackendUnavailableException if the creation fails
     */
    public ChatRoomView create(String chatUser, String name, List<String> invitees) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("A conversation requires a name");
        }
        return backend.createRoom(chatUser, name.strip(), invitees == null ? List.of() : invitees);
    }

    /**
     * @param chatUser the authenticated inviter
     * @param roomId   the conversation to invite into
     * @param invitee  the user name being invited
     * @throws IllegalArgumentException        if no user was named
     * @throws RoomNotFoundException           if the conversation is not one of the inviter's
     * @throws ChatBackendUnavailableException if the invitation fails
     */
    public void invite(String chatUser, String roomId, String invitee) {
        if (invitee == null || invitee.isBlank()) {
            throw new IllegalArgumentException("A user to invite is required");
        }
        userRooms.select(userRooms.roomsOf(chatUser), roomId);
        backend.invite(chatUser, roomId, invitee.strip());
    }
}
