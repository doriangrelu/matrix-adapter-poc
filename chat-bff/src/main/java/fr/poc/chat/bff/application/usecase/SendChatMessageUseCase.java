package fr.poc.chat.bff.application.usecase;

import fr.poc.chat.bff.application.service.RoomAccessService;
import fr.poc.chat.bff.domain.exception.ChatBackendUnavailableException;
import fr.poc.chat.bff.domain.model.ChatMessageView;
import fr.poc.chat.bff.domain.port.ChatBackendPort;

/**
 * Forwards what an authenticated user typed to the chat backend.
 *
 * <p>Nothing is echoed to the browsers from here: the message comes back to all of them through
 * the relay, which guarantees that what is displayed is really what the homeserver stored. A
 * message that failed to persist is therefore never shown.
 */
public class SendChatMessageUseCase {

    private final ChatBackendPort backend;
    private final RoomAccessService roomAccess;

    /**
     * @param backend    the chat backend to publish to
     * @param roomAccess checks that the conversation is available
     */
    public SendChatMessageUseCase(ChatBackendPort backend, RoomAccessService roomAccess) {
        this.backend = backend;
        this.roomAccess = roomAccess;
    }

    /**
     * @param chatUser the authenticated author, taken from the session and never from the payload
     * @param body     the text typed by the user; surrounding whitespace is trimmed
     * @return the acknowledged message
     * @throws IllegalArgumentException        if the body is blank
     * @throws ChatBackendUnavailableException if the backend is unreachable
     */
    public ChatMessageView handle(String chatUser, String body) {
        if (body == null || body.isBlank()) {
            throw new IllegalArgumentException("An empty message cannot be sent");
        }
        roomAccess.currentRoom();
        return backend.send(chatUser, body.strip());
    }
}
