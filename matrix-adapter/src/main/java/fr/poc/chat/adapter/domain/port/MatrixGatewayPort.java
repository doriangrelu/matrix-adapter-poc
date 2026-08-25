package fr.poc.chat.adapter.domain.port;

import fr.poc.chat.adapter.domain.exception.MatrixCommunicationException;
import fr.poc.chat.adapter.domain.model.ChatRoom;
import fr.poc.chat.adapter.domain.model.MatrixSession;
import fr.poc.chat.adapter.domain.model.RoomEvent;
import fr.poc.chat.adapter.domain.model.RoomId;
import fr.poc.chat.adapter.domain.model.SyncResult;

import java.util.List;
import java.util.Optional;

/**
 * Driven port: everything the adapter needs from a Matrix homeserver.
 *
 * <p>Rooms and membership are the homeserver's business, not the adapter's — this port asks, it
 * never decides. Message bodies, on the other hand, cross it already encrypted: this interface
 * knows nothing about their content.
 *
 * <p>Technical failures are reported as {@link MatrixCommunicationException} so that the use cases
 * never see a transport exception.
 */
public interface MatrixGatewayPort {

    /**
     * Registers a user, doing nothing if the localpart is already taken.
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
     * Lists the rooms the session holder has joined, with their display names.
     *
     * @param session the session to inspect
     * @return the joined rooms, ordered by name
     * @throws MatrixCommunicationException if the homeserver cannot be read
     */
    List<ChatRoom> listJoinedRooms(MatrixSession session);

    /**
     * Creates a private room and invites the given users.
     *
     * @param session  the session creating the room
     * @param name     the display name of the room
     * @param invitees fully qualified Matrix identities to invite, possibly empty
     * @return the created room
     * @throws MatrixCommunicationException if the creation fails
     */
    ChatRoom createRoom(MatrixSession session, String name, List<String> invitees);

    /**
     * Invites a user to a room the session holder is a member of.
     *
     * @param session the session issuing the invitation
     * @param roomId  the room to invite into
     * @param userId  the fully qualified Matrix identity to invite
     * @throws MatrixCommunicationException if the homeserver refuses the invitation
     */
    void invite(MatrixSession session, RoomId roomId, String userId);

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
     * @throws MatrixCommunicationException if the message cannot be delivered, in particular when
     *                                      the user is not a member of the room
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
     * Long-polls the homeserver for what is new in <em>every</em> room of the session holder.
     * The call blocks until something happens or the timeout expires.
     *
     * @param session       the session draining the timeline
     * @param since         the cursor returned by the previous round; {@code null} means "start
     *                      from now", in which case the returned events must be discarded
     * @param timeoutMillis how long the homeserver may hold the request open
     * @return the new cursor, the events and the pending invitations
     * @throws MatrixCommunicationException if the round fails
     */
    SyncResult sync(MatrixSession session, String since, int timeoutMillis);
}
