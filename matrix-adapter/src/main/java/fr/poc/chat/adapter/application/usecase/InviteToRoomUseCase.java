package fr.poc.chat.adapter.application.usecase;

import fr.poc.chat.adapter.application.service.MatrixSessionService;
import fr.poc.chat.adapter.application.service.RoomMembershipService;
import fr.poc.chat.adapter.domain.exception.MatrixCommunicationException;
import fr.poc.chat.adapter.domain.exception.RoomNotAccessibleException;
import fr.poc.chat.adapter.domain.exception.UnknownChatUserException;
import fr.poc.chat.adapter.domain.model.MatrixSession;
import fr.poc.chat.adapter.domain.model.RoomId;
import fr.poc.chat.adapter.domain.port.ChatUserDirectoryPort;
import fr.poc.chat.adapter.domain.port.MatrixGatewayPort;

/**
 * Invites a chat user into an existing conversation.
 *
 * <p>Whether the inviter is actually allowed to invite is Matrix's decision — power levels belong
 * to the room state, not to the adapter.
 */
public class InviteToRoomUseCase {

    private final MatrixGatewayPort matrixGateway;
    private final MatrixSessionService sessions;
    private final RoomMembershipService memberships;
    private final ChatUserDirectoryPort userDirectory;
    private final String serverName;

    /**
     * @param matrixGateway the homeserver issuing the invitation
     * @param sessions      resolves the inviter's Matrix session
     * @param memberships   checks that the inviter is in the room
     * @param userDirectory checks that the invited user exists
     * @param serverName    Matrix server name, to build the fully qualified identity to invite
     */
    public InviteToRoomUseCase(MatrixGatewayPort matrixGateway,
                               MatrixSessionService sessions,
                               RoomMembershipService memberships,
                               ChatUserDirectoryPort userDirectory,
                               String serverName) {
        this.matrixGateway = matrixGateway;
        this.sessions = sessions;
        this.memberships = memberships;
        this.userDirectory = userDirectory;
        this.serverName = serverName;
    }

    /**
     * @param inviterLocalpart the chat user issuing the invitation
     * @param roomId           the room to invite into
     * @param inviteeLocalpart the chat user being invited
     * @throws UnknownChatUserException     if either user is unknown
     * @throws RoomNotAccessibleException   if the inviter has not joined that room
     * @throws MatrixCommunicationException if the homeserver refuses the invitation
     */
    public void handle(String inviterLocalpart, String roomId, String inviteeLocalpart) {
        MatrixSession session = sessions.sessionOf(inviterLocalpart);
        RoomId room = new RoomId(roomId);
        memberships.requireMembership(session, room);
        String invitee = userDirectory.findByLocalpart(inviteeLocalpart)
                .map(credentials -> "@" + credentials.localpart() + ":" + serverName)
                .orElseThrow(() -> new UnknownChatUserException(inviteeLocalpart));
        matrixGateway.invite(session, room, invitee);
    }
}
