package fr.poc.chat.adapter.application.usecase;

import fr.poc.chat.adapter.application.service.MatrixSessionService;
import fr.poc.chat.adapter.application.service.MessageProtectionService;
import fr.poc.chat.adapter.application.service.RoomDirectoryService;
import fr.poc.chat.adapter.domain.exception.MatrixCommunicationException;
import fr.poc.chat.adapter.domain.exception.UnknownChatUserException;
import fr.poc.chat.adapter.domain.model.ChatMessage;
import fr.poc.chat.adapter.domain.model.MatrixSession;
import fr.poc.chat.adapter.domain.model.RoomId;
import fr.poc.chat.adapter.domain.port.MatrixGatewayPort;

import java.time.Instant;

/**
 * Publishes a message on behalf of a chat user, encrypted before it reaches the homeserver.
 *
 * <p>The message is sent with the author's own Matrix session rather than a shared technical one,
 * so the homeserver records the real author and the room's membership rules still apply.
 */
public class SendMessageUseCase {

    private final MatrixGatewayPort matrixGateway;
    private final MatrixSessionService sessions;
    private final RoomDirectoryService rooms;
    private final MessageProtectionService protection;

    /**
     * @param matrixGateway the homeserver to publish to
     * @param sessions      resolves the author's Matrix session
     * @param rooms         resolves the conversation
     * @param protection    encrypts the body on its way out
     */
    public SendMessageUseCase(MatrixGatewayPort matrixGateway,
                              MatrixSessionService sessions,
                              RoomDirectoryService rooms,
                              MessageProtectionService protection) {
        this.matrixGateway = matrixGateway;
        this.sessions = sessions;
        this.rooms = rooms;
        this.protection = protection;
    }

    /**
     * Encrypts the body, then hands it to the homeserver.
     *
     * <p>The returned message is an acknowledgement, not what subscribers will display: the same
     * message reaches them through {@link RelayRoomEventsUseCase} once the homeserver has stored
     * it.
     *
     * @param command the message to publish
     * @return the published message, in clear text, carrying the event id assigned by Matrix
     * @throws UnknownChatUserException     if the author is not an authorised chat user
     * @throws MatrixCommunicationException if the homeserver refuses the message
     */
    public ChatMessage handle(SendMessageCommand command) {
        MatrixSession session = sessions.sessionOf(command.authorLocalpart());
        RoomId room = rooms.defaultRoom();
        String eventId = matrixGateway.sendMessage(session, room, protection.protect(command.body()));
        return new ChatMessage(eventId, room, session.userId(), command.body(), Instant.now());
    }
}
