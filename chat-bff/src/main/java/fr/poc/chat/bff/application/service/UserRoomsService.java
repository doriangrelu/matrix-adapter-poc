package fr.poc.chat.bff.application.service;

import fr.poc.chat.bff.domain.exception.ChatBackendUnavailableException;
import fr.poc.chat.bff.domain.exception.RoomNotFoundException;
import fr.poc.chat.bff.domain.model.ChatRoomView;
import fr.poc.chat.bff.domain.port.ChatBackendPort;

import java.util.List;
import java.util.Optional;

/**
 * Application service: answers which conversations a user has, and which one they are looking at.
 *
 * <p>Nothing is cached here. The room list is Matrix state: a room created by somebody else, or an
 * invitation just accepted, must show up on the next page load, which a local copy would delay or
 * contradict.
 *
 * <p>Shared by the workspace, sending and invitation use cases; since a use case must never call
 * another use case, that lookup lives here.
 */
public class UserRoomsService {

    private final ChatBackendPort backend;

    /**
     * @param backend the chat backend that owns the rooms
     */
    public UserRoomsService(ChatBackendPort backend) {
        this.backend = backend;
    }

    /**
     * @param chatUser the authenticated user
     * @return that user's conversations, ordered by name
     * @throws ChatBackendUnavailableException if the backend is unreachable
     */
    public List<ChatRoomView> roomsOf(String chatUser) {
        return backend.rooms(chatUser);
    }

    /**
     * Picks the conversation to display: the requested one, or the first available otherwise.
     *
     * @param rooms    the user's conversations
     * @param roomId   the conversation asked for, may be {@code null}
     * @return the conversation to display, or {@link Optional#empty()} if the user has none yet
     * @throws RoomNotFoundException if a conversation was asked for but is not one of the user's
     */
    public Optional<ChatRoomView> select(List<ChatRoomView> rooms, String roomId) {
        if (roomId == null || roomId.isBlank()) {
            return rooms.stream().findFirst();
        }
        return Optional.of(rooms.stream()
                .filter(room -> room.id().equals(roomId))
                .findFirst()
                .orElseThrow(() -> new RoomNotFoundException(roomId)));
    }
}
