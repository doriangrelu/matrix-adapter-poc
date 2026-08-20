package fr.poc.chat.adapter.application.usecase;

import fr.poc.chat.adapter.application.service.MatrixSessionService;
import fr.poc.chat.adapter.application.service.MessageProtectionService;
import fr.poc.chat.adapter.application.service.RoomDirectoryService;
import fr.poc.chat.adapter.domain.exception.MatrixCommunicationException;
import fr.poc.chat.adapter.domain.exception.UnknownChatUserException;
import fr.poc.chat.adapter.domain.model.ChatMessage;
import fr.poc.chat.adapter.domain.model.MatrixSession;
import fr.poc.chat.adapter.domain.port.MatrixGatewayPort;

import java.util.List;

/**
 * Returns the decrypted history of the conversation, as seen by a given chat user.
 *
 * <p>Reading with the user's own session rather than a technical one means the homeserver decides
 * what that user is allowed to see, instead of the adapter having to filter afterwards.
 */
public class GetRoomHistoryUseCase {

    private final MatrixGatewayPort matrixGateway;
    private final MatrixSessionService sessions;
    private final RoomDirectoryService rooms;
    private final MessageProtectionService protection;

    /**
     * @param matrixGateway the homeserver to read from
     * @param sessions      resolves the reader's Matrix session
     * @param rooms         resolves the conversation
     * @param protection    deciphers the stored bodies
     */
    public GetRoomHistoryUseCase(MatrixGatewayPort matrixGateway,
                                 MatrixSessionService sessions,
                                 RoomDirectoryService rooms,
                                 MessageProtectionService protection) {
        this.matrixGateway = matrixGateway;
        this.sessions = sessions;
        this.rooms = rooms;
        this.protection = protection;
    }

    /**
     * @param readerLocalpart the chat user asking for the history
     * @param limit           the maximum number of messages to return
     * @return the messages in clear text, oldest first
     * @throws UnknownChatUserException     if the reader is not an authorised chat user
     * @throws MatrixCommunicationException if the homeserver cannot be read
     */
    public List<ChatMessage> handle(String readerLocalpart, int limit) {
        MatrixSession session = sessions.sessionOf(readerLocalpart);
        return matrixGateway.fetchHistory(session, rooms.defaultRoom(), limit).stream()
                .map(protection::reveal)
                .toList();
    }
}
