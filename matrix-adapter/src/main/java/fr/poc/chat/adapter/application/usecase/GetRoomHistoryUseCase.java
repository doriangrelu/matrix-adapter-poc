package fr.poc.chat.adapter.application.usecase;

import fr.poc.chat.adapter.application.service.MatrixSessionService;
import fr.poc.chat.adapter.application.service.MessageProtectionService;
import fr.poc.chat.adapter.application.service.RoomMembershipService;
import fr.poc.chat.adapter.domain.exception.MatrixCommunicationException;
import fr.poc.chat.adapter.domain.exception.RoomNotAccessibleException;
import fr.poc.chat.adapter.domain.exception.UnknownChatUserException;
import fr.poc.chat.adapter.domain.model.ChatMessage;
import fr.poc.chat.adapter.domain.model.MatrixSession;
import fr.poc.chat.adapter.domain.model.RoomId;
import fr.poc.chat.adapter.domain.port.MatrixGatewayPort;

import java.util.List;

/**
 * Returns the decrypted history of one conversation, as seen by a given chat user.
 *
 * <p>Reading with the user's own session means Matrix decides what that user may see.
 */
public class GetRoomHistoryUseCase {

    private final MatrixGatewayPort matrixGateway;
    private final MatrixSessionService sessions;
    private final RoomMembershipService memberships;
    private final MessageProtectionService protection;

    /**
     * @param matrixGateway the homeserver to read from
     * @param sessions      resolves the reader's Matrix session
     * @param memberships   checks that the reader is in the room
     * @param protection    deciphers the stored bodies
     */
    public GetRoomHistoryUseCase(MatrixGatewayPort matrixGateway,
                                 MatrixSessionService sessions,
                                 RoomMembershipService memberships,
                                 MessageProtectionService protection) {
        this.matrixGateway = matrixGateway;
        this.sessions = sessions;
        this.memberships = memberships;
        this.protection = protection;
    }

    /**
     * @param readerLocalpart the chat user asking for the history
     * @param roomId          the conversation to read
     * @param limit           the maximum number of messages to return
     * @return the messages in clear text, oldest first
     * @throws UnknownChatUserException     if the reader is not an authorised chat user
     * @throws RoomNotAccessibleException   if the reader has not joined that room
     * @throws MatrixCommunicationException if the homeserver cannot be read
     */
    public List<ChatMessage> handle(String readerLocalpart, String roomId, int limit) {
        MatrixSession session = sessions.sessionOf(readerLocalpart);
        RoomId room = new RoomId(roomId);
        memberships.requireMembership(session, room);
        return matrixGateway.fetchHistory(session, room, limit).stream()
                .map(protection::reveal)
                .toList();
    }
}
