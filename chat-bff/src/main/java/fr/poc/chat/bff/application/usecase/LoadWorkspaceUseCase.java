package fr.poc.chat.bff.application.usecase;

import fr.poc.chat.bff.application.service.UserRoomsService;
import fr.poc.chat.bff.domain.exception.ChatBackendUnavailableException;
import fr.poc.chat.bff.domain.model.ChatMessageView;
import fr.poc.chat.bff.domain.model.ChatRoomView;
import fr.poc.chat.bff.domain.port.ChatBackendPort;

import java.util.List;
import java.util.Optional;

/**
 * Loads what has to be rendered when a user opens the chat: their conversations, the one they are
 * looking at, and its history.
 *
 * <p>Gathering all of it in one call is precisely what a BFF is for — the page is served complete,
 * and the browser only opens its STOMP connection afterwards to receive what happens next.
 */
public class LoadWorkspaceUseCase {

    private final ChatBackendPort backend;
    private final UserRoomsService userRooms;
    private final int historySize;

    /**
     * @param backend     the chat backend to read from
     * @param userRooms   resolves the conversations of the user
     * @param historySize how many past messages to display
     */
    public LoadWorkspaceUseCase(ChatBackendPort backend, UserRoomsService userRooms, int historySize) {
        this.backend = backend;
        this.userRooms = userRooms;
        this.historySize = historySize;
    }

    /**
     * @param chatUser       the authenticated user opening the page
     * @param requestedRoom  the conversation asked for, {@code null} to take the first one
     * @return the state of the page
     * @throws ChatBackendUnavailableException if the backend is not ready yet
     */
    public Workspace handle(String chatUser, String requestedRoom) {
        List<ChatRoomView> rooms = userRooms.roomsOf(chatUser);
        Optional<ChatRoomView> selected = userRooms.select(rooms, requestedRoom);
        List<ChatMessageView> messages = selected
                .map(room -> backend.history(chatUser, room.id(), historySize))
                .orElseGet(List::of);
        return new Workspace(rooms, selected.orElse(null), messages);
    }

    /**
     * The state of the chat page at load time.
     *
     * @param rooms    every conversation of the user, ordered by name
     * @param selected the conversation being displayed, {@code null} when the user has none yet
     * @param messages the history of the selected conversation, oldest first
     */
    public record Workspace(List<ChatRoomView> rooms, ChatRoomView selected, List<ChatMessageView> messages) {
    }
}
