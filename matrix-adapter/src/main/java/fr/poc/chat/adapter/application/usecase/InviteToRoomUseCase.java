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
 * Invite un utilisateur du chat dans une conversation existante.
 *
 * <p>Savoir si celui qui invite en a le droit est une décision de Matrix : les niveaux de pouvoir
 * appartiennent à l'état du salon, pas à l'adapter.
 */
public class InviteToRoomUseCase {

    private final MatrixGatewayPort matrixGateway;
    private final MatrixSessionService sessions;
    private final RoomMembershipService memberships;
    private final ChatUserDirectoryPort userDirectory;
    private final String serverName;

    /**
     * @param matrixGateway le homeserver qui émet l'invitation
     * @param sessions      résout la session Matrix de celui qui invite
     * @param memberships   vérifie que celui qui invite est bien dans le salon
     * @param userDirectory vérifie que l'utilisateur invité existe
     * @param serverName    nom du serveur Matrix, pour construire l'identité à inviter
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
     * @param inviterLocalpart l'utilisateur du chat qui émet l'invitation
     * @param roomId           le salon dans lequel inviter
     * @param inviteeLocalpart l'utilisateur du chat invité
     * @throws UnknownChatUserException     si l'un des deux utilisateurs est inconnu
     * @throws RoomNotAccessibleException   si celui qui invite n'a pas rejoint ce salon
     * @throws MatrixCommunicationException si le homeserver refuse l'invitation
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