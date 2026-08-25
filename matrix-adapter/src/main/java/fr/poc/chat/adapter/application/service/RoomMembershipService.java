package fr.poc.chat.adapter.application.service;

import fr.poc.chat.adapter.domain.exception.RoomNotAccessibleException;
import fr.poc.chat.adapter.domain.model.ChatRoom;
import fr.poc.chat.adapter.domain.model.MatrixSession;
import fr.poc.chat.adapter.domain.model.RoomId;
import fr.poc.chat.adapter.domain.port.MatrixGatewayPort;

import java.util.List;

/**
 * Application service: answers "which rooms does this user have, and may they touch that one?".
 *
 * <p>The answer always comes from Matrix, never from a local cache: membership is state the
 * homeserver owns, and duplicating it here would mean maintaining a second, divergent truth.
 *
 * <p>Shared by the listing, sending, history and invitation use cases; since a use case must never
 * call another use case, that lookup lives here.
 */
public class RoomMembershipService {

    private final MatrixGatewayPort matrixGateway;

    /**
     * @param matrixGateway the homeserver holding the membership state
     */
    public RoomMembershipService(MatrixGatewayPort matrixGateway) {
        this.matrixGateway = matrixGateway;
    }

    /**
     * @param session the user's Matrix session
     * @return the rooms that user has joined
     */
    public List<ChatRoom> roomsOf(MatrixSession session) {
        return matrixGateway.listJoinedRooms(session);
    }

    /**
     * Checks that a user may act in a room, and returns it.
     *
     * <p>Matrix would refuse the operation anyway; asking first turns a raw {@code 403} from the
     * homeserver into a failure the callers can describe.
     *
     * @param session the user's Matrix session
     * @param roomId  the room being aimed at
     * @return the room, as the user sees it
     * @throws RoomNotAccessibleException if the user has not joined that room
     */
    public ChatRoom requireMembership(MatrixSession session, RoomId roomId) {
        return roomsOf(session).stream()
                .filter(room -> room.id().equals(roomId))
                .findFirst()
                .orElseThrow(() -> new RoomNotAccessibleException(session.userId().localpart(), roomId.value()));
    }
}
