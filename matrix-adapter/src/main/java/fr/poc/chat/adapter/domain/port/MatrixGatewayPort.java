package fr.poc.chat.adapter.domain.port;

import fr.poc.chat.adapter.domain.exception.MatrixCommunicationException;
import fr.poc.chat.adapter.domain.model.MatrixSession;
import fr.poc.chat.adapter.domain.model.RoomEvent;
import fr.poc.chat.adapter.domain.model.RoomId;
import fr.poc.chat.adapter.domain.model.SyncResult;

import java.util.List;
import java.util.Optional;

/**
 * Driven port: everything the adapter needs from a Matrix homeserver.
 *
 * <p>The Client-Server API vocabulary stops here. Implementations live in the infrastructure
 * layer and are free to speak HTTP, gRPC or anything else; they signal any technical failure with
 * a {@link MatrixCommunicationException} so that the use cases never see a transport exception.
 */
public interface MatrixGatewayPort {

    /**
     * Registers a user on the homeserver, doing nothing if the localpart is already taken, so
     * that provisioning can run at every boot.
     *
     * @param localpart the Matrix localpart to create
     * @param password  the password to set
     * @throws MatrixCommunicationException if the homeserver rejects the registration for any
     *                                      other reason than the user already existing
     */
    void registerIfAbsent(String localpart, String password);

    /**
     * Opens a session for a user.
     *
     * @param localpart the Matrix localpart to log in as
     * @param password  the matching password
     * @return the opened session, or {@link Optional#empty()} if the credentials were rejected
     */
    Optional<MatrixSession> login(String localpart, String password);

    /**
     * Looks up the room hidden behind a human readable alias.
     *
     * @param fullAlias the alias, domain included, e.g. {@code #poc-chat:localhost}
     * @return the room, or {@link Optional#empty()} if no room carries that alias yet
     */
    Optional<RoomId> resolveAlias(String fullAlias);

    /**
     * Creates a room owned by the session holder.
     *
     * @param session         the session creating the room
     * @param aliasLocalpart  the local part of the alias to publish, e.g. {@code poc-chat}
     * @param displayName     the human readable name of the room
     * @return the identifier the homeserver assigned to the new room
     * @throws MatrixCommunicationException if the creation fails
     */
    RoomId createRoom(MatrixSession session, String aliasLocalpart, String displayName);

    /**
     * Makes the session holder a member of a room; joining twice is harmless.
     *
     * @param session the session joining the room
     * @param roomId  the room to join
     * @throws MatrixCommunicationException if the homeserver refuses the join
     */
    void join(MatrixSession session, RoomId roomId);

    /**
     * Publishes a message in a room.
     *
     * @param session       the session authoring the message
     * @param roomId        the target room
     * @param protectedBody the body <em>already</em> encrypted by the application layer; this port
     *                      never ciphers anything itself
     * @return the identifier the homeserver assigned to the created event
     * @throws MatrixCommunicationException if the message cannot be delivered
     */
    String sendMessage(MatrixSession session, RoomId roomId, String protectedBody);

    /**
     * Returns the latest messages of a room, oldest first, with their stored (ciphered) bodies.
     *
     * @param session the session reading the room
     * @param roomId  the room to read
     * @param limit   the maximum number of events to return
     * @return the events, oldest first, possibly empty
     * @throws MatrixCommunicationException if the history cannot be read
     */
    List<RoomEvent> fetchHistory(MatrixSession session, RoomId roomId, int limit);

    /**
     * Long-polls the homeserver for new events. The call blocks until something happens or the
     * timeout expires, so it is meant to be driven by a dedicated thread.
     *
     * @param session       the session draining the timeline
     * @param since         the cursor returned by the previous round; {@code null} means "start
     *                      from now", in which case the returned events must be discarded
     * @param timeoutMillis how long the homeserver may hold the request open
     * @return the new cursor and the events that occurred
     * @throws MatrixCommunicationException if the round fails
     */
    SyncResult sync(MatrixSession session, String since, int timeoutMillis);
}
