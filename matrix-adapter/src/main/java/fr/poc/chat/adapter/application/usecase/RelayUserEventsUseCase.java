package fr.poc.chat.adapter.application.usecase;

import fr.poc.chat.adapter.application.service.MatrixSessionService;
import fr.poc.chat.adapter.application.service.MessageProtectionService;
import fr.poc.chat.adapter.domain.exception.MatrixCommunicationException;
import fr.poc.chat.adapter.domain.model.MatrixSession;
import fr.poc.chat.adapter.domain.model.RoomEvent;
import fr.poc.chat.adapter.domain.model.RoomId;
import fr.poc.chat.adapter.domain.model.SyncResult;
import fr.poc.chat.adapter.domain.model.UserChatEvent;
import fr.poc.chat.adapter.domain.port.MatrixGatewayPort;
import fr.poc.chat.adapter.domain.port.SyncCursorStorePort;
import fr.poc.chat.adapter.domain.port.UserEventPublisherPort;

/**
 * Drains the timeline of <em>one</em> chat user and republishes, decrypted, what appears in it.
 *
 * <p>Draining per user rather than with a single relay account is what makes multi-room work
 * without the adapter having to reason about who may see what: a message shows up in a user's sync
 * precisely when Matrix considers they are entitled to it.
 *
 * <p>Pending invitations are accepted along the way, which is how a room created by somebody else
 * appears in a user's list.
 *
 * <p>One call performs a single long-polling round; the scheduling belongs to the infrastructure.
 * The cursor is persisted after every round, so a restart resumes exactly where it stopped.
 */
public class RelayUserEventsUseCase {

    private final MatrixGatewayPort matrixGateway;
    private final MatrixSessionService sessions;
    private final MessageProtectionService protection;
    private final SyncCursorStorePort cursors;
    private final UserEventPublisherPort publisher;
    private final int syncTimeoutMillis;

    /**
     * @param matrixGateway     the homeserver to drain
     * @param sessions          resolves the user's Matrix session
     * @param protection        deciphers the stored bodies
     * @param cursors           remembers how far the timeline was drained
     * @param publisher         where the messages are emitted
     * @param syncTimeoutMillis how long the homeserver may hold a sync request open
     */
    public RelayUserEventsUseCase(MatrixGatewayPort matrixGateway,
                                  MatrixSessionService sessions,
                                  MessageProtectionService protection,
                                  SyncCursorStorePort cursors,
                                  UserEventPublisherPort publisher,
                                  int syncTimeoutMillis) {
        this.matrixGateway = matrixGateway;
        this.sessions = sessions;
        this.protection = protection;
        this.cursors = cursors;
        this.publisher = publisher;
        this.syncTimeoutMillis = syncTimeoutMillis;
    }

    /**
     * Runs one long-polling round for one user: accepts pending invitations, then publishes the
     * messages that appeared.
     *
     * <p>The very first round of a brand new user only positions the cursor. Matrix answers a
     * cursor-less sync with the whole current state, which would otherwise be replayed as if it
     * were live traffic.
     *
     * @param localpart the chat user whose timeline is drained
     * @throws MatrixCommunicationException if the round fails; the caller is expected to retry,
     *                                      the stored cursor being left untouched
     */
    public void pumpOnce(String localpart) {
        MatrixSession session = sessions.sessionOf(localpart);
        String cursor = cursors.findByLocalpart(localpart).orElse(null);
        boolean priming = cursor == null;

        SyncResult result = matrixGateway.sync(session, cursor, syncTimeoutMillis);

        for (RoomId invitation : result.invitations()) {
            matrixGateway.join(session, invitation);
        }

        if (!priming) {
            for (RoomEvent event : result.events()) {
                publisher.publish(new UserChatEvent(localpart, protection.reveal(event)));
            }
        }
        cursors.save(localpart, result.nextBatch());
    }
}
