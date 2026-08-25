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

import java.time.Instant;

/**
 * Publishes a message on behalf of a chat user, in one of the rooms that user has joined,
 * encrypted before it reaches the homeserver.
 *
 * <p>The message is sent with the author's own Matrix session, so the homeserver records the real
 * author and applies the room's own rules.
 */
public class SendMessageUseCase {

    private final MatrixGatewayPort matrixGateway;
    private final MatrixSessionService sessions;
    private final RoomMembershipService memberships;
    private final MessageProtectionService protection;

    /**
     * @param matrixGateway the homeserver to publish to
     * @param sessions      resolves the author's Matrix session
     * @param memberships   checks that the author is in the room
     * @param protection    encrypts the body on its way out
     */
    public SendMessageUseCase(MatrixGatewayPort matrixGateway,
                              MatrixSessionService sessions,
                              RoomMembershipService memberships,
                              MessageProtectionService protection) {
        this.matrixGateway = matrixGateway;
        this.sessions = sessions;
        this.memberships = memberships;
        this.protection = protection;
    }

    /**
     * Encrypts the body, then hands it to Matrix.
     *
     * <p>The returned message is an acknowledgement, not what subscribers will display: the same
     * message reaches every member through their own timeline, once the homeserver has stored it.
     *
     * @param command the message to publish
     * @return the published message, in clear text, carrying the event id assigned by Matrix
     * @throws UnknownChatUserException     if the author is not an authorised chat user
     * @throws RoomNotAccessibleException   if the author has not joined that room
     * @throws MatrixCommunicationException if the homeserver refuses the message
     */
    public ChatMessage handle(SendMessageCommand command) {
        MatrixSession session = sessions.sessionOf(command.authorLocalpart());
        RoomId room = new RoomId(command.roomId());
        memberships.requireMembership(session, room);
        String eventId = matrixGateway.sendMessage(session, room, protection.protect(command.body()));
        return new ChatMessage(eventId, room, session.userId(), command.body(), Instant.now());
    }
}
