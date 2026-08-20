package fr.poc.chat.bff.application.usecase;

import fr.poc.chat.bff.application.service.RoomAccessService;
import fr.poc.chat.bff.domain.exception.ChatBackendUnavailableException;
import fr.poc.chat.bff.domain.model.ChatMessageView;
import fr.poc.chat.bff.domain.model.ChatRoom;
import fr.poc.chat.bff.domain.port.ChatBackendPort;

import java.util.List;

/**
 * Loads everything that has to be rendered when a user opens the chat page.
 *
 * <p>Gathering the room and the history in one call is precisely what a BFF is for: the page is
 * served complete, and the browser only opens its STOMP connection afterwards to receive what
 * happens next.
 */
public class LoadConversationUseCase {

    private final ChatBackendPort backend;
    private final RoomAccessService roomAccess;
    private final int historySize;

    /**
     * @param backend     the chat backend to read from
     * @param roomAccess  resolves the conversation
     * @param historySize how many past messages to display
     */
    public LoadConversationUseCase(ChatBackendPort backend, RoomAccessService roomAccess, int historySize) {
        this.backend = backend;
        this.roomAccess = roomAccess;
        this.historySize = historySize;
    }

    /**
     * @param chatUser the authenticated user opening the page
     * @return the conversation and its latest messages
     * @throws ChatBackendUnavailableException if the backend is not ready yet
     */
    public Conversation handle(String chatUser) {
        ChatRoom room = roomAccess.currentRoom();
        List<ChatMessageView> messages = backend.history(chatUser, historySize);
        return new Conversation(room, messages);
    }

    /**
     * The state of the chat page at load time.
     *
     * @param room     the conversation being displayed
     * @param messages its latest messages, oldest first
     */
    public record Conversation(ChatRoom room, List<ChatMessageView> messages) {
    }
}
