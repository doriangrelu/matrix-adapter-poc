package fr.poc.chat.adapter.application.usecase;

import fr.poc.chat.adapter.application.service.MatrixSessionService;
import fr.poc.chat.adapter.application.service.MessageProtectionService;
import fr.poc.chat.adapter.application.service.RoomDirectoryService;
import fr.poc.chat.adapter.domain.exception.MatrixCommunicationException;
import fr.poc.chat.adapter.domain.model.ChatMessage;
import fr.poc.chat.adapter.domain.model.RoomEvent;
import fr.poc.chat.adapter.domain.model.RoomId;
import fr.poc.chat.adapter.domain.model.SyncResult;
import fr.poc.chat.adapter.domain.port.ChatEventPublisherPort;
import fr.poc.chat.adapter.domain.port.MatrixGatewayPort;

/**
 * Drains the homeserver timeline with a dedicated relay account and republishes every message,
 * decrypted, to the subscribers of the adapter.
 *
 * <p>This is what makes the homeserver the single source of truth: a message is broadcast because
 * Synapse stored it, not because someone claimed to have sent it. It also means one sync loop
 * serves every connected user, instead of one per session.
 *
 * <p>The instance is stateful — it owns the sync cursor — and is meant to be driven by a single
 * thread; the scheduling itself belongs to the infrastructure layer.
 */
public class RelayRoomEventsUseCase {

    private final MatrixGatewayPort matrixGateway;
    private final MatrixSessionService sessions;
    private final RoomDirectoryService rooms;
    private final MessageProtectionService protection;
    private final ChatEventPublisherPort publisher;
    private final String relayLocalpart;
    private final int syncTimeoutMillis;

    private String cursor;

    /**
     * @param matrixGateway     the homeserver to drain
     * @param sessions          opens the session of the relay account
     * @param rooms             tells which conversation is watched
     * @param protection        deciphers the stored bodies
     * @param publisher         where the deciphered messages are broadcast
     * @param relayLocalpart    the technical account draining the timeline
     * @param syncTimeoutMillis how long the homeserver may hold a sync request open
     */
    public RelayRoomEventsUseCase(MatrixGatewayPort matrixGateway,
                                  MatrixSessionService sessions,
                                  RoomDirectoryService rooms,
                                  MessageProtectionService protection,
                                  ChatEventPublisherPort publisher,
                                  String relayLocalpart,
                                  int syncTimeoutMillis) {
        this.matrixGateway = matrixGateway;
        this.sessions = sessions;
        this.rooms = rooms;
        this.protection = protection;
        this.publisher = publisher;
        this.relayLocalpart = relayLocalpart;
        this.syncTimeoutMillis = syncTimeoutMillis;
    }

    /**
     * Runs one long-polling round: blocks until the homeserver has something to say or the
     * timeout expires, then publishes what belongs to the watched room.
     *
     * <p>The very first round only positions the cursor. Matrix answers a cursor-less sync with
     * the whole current state, which would otherwise be replayed to the browsers as if it were
     * live traffic.
     *
     * @throws MatrixCommunicationException if the round fails; the caller is expected to retry,
     *                                      the cursor being kept intact
     */
    public void pumpOnce() {
        boolean priming = cursor == null;
        SyncResult result = matrixGateway.sync(sessions.sessionOf(relayLocalpart), cursor, syncTimeoutMillis);
        cursor = result.nextBatch();
        if (priming) {
            return;
        }
        RoomId watched = rooms.defaultRoom();
        for (RoomEvent event : result.events()) {
            if (watched.equals(event.roomId())) {
                ChatMessage message = protection.reveal(event);
                publisher.publish(message);
            }
        }
    }
}
