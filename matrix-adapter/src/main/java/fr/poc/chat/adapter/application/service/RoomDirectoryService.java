package fr.poc.chat.adapter.application.service;

import fr.poc.chat.adapter.domain.exception.MatrixCommunicationException;
import fr.poc.chat.adapter.domain.model.RoomId;
import fr.poc.chat.adapter.domain.port.MatrixGatewayPort;

import java.util.concurrent.atomic.AtomicReference;

/**
 * Application service: resolves, then caches, the room backing the POC conversation.
 *
 * <p>The room identifier is assigned by the homeserver and only discoverable through its alias, so
 * resolving it once and remembering it spares a lookup on every message. The cache is an
 * {@link AtomicReference} because the relay thread and the HTTP threads share this instance.
 *
 * <p>Used by the provisioning, relay and default-room use cases.
 */
public class RoomDirectoryService {

    private final MatrixGatewayPort matrixGateway;
    private final String fullAlias;
    private final AtomicReference<RoomId> cachedRoom = new AtomicReference<>();

    /**
     * @param matrixGateway the homeserver to resolve the alias against
     * @param fullAlias     the alias of the conversation, e.g. {@code #poc-chat:localhost}
     */
    public RoomDirectoryService(MatrixGatewayPort matrixGateway, String fullAlias) {
        this.matrixGateway = matrixGateway;
        this.fullAlias = fullAlias;
    }

    /**
     * @return the alias of the conversation this POC is about
     */
    public String fullAlias() {
        return fullAlias;
    }

    /**
     * Returns the room backing the conversation, resolving it on first use.
     *
     * @return the room identifier
     * @throws MatrixCommunicationException if the room has not been provisioned yet, which happens
     *                                      while the homeserver is still starting up
     */
    public RoomId defaultRoom() {
        RoomId known = cachedRoom.get();
        if (known != null) {
            return known;
        }
        RoomId resolved = matrixGateway.resolveAlias(fullAlias)
                .orElseThrow(() -> new MatrixCommunicationException("Room alias not provisioned yet: " + fullAlias));
        cachedRoom.compareAndSet(null, resolved);
        return cachedRoom.get();
    }

    /**
     * Seeds the cache with a room the provisioning just created, sparing a lookup.
     *
     * @param roomId the room to remember
     */
    public void remember(RoomId roomId) {
        cachedRoom.set(roomId);
    }
}
