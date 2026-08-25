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

import java.util.List;

/**
 * Renvoie l'historique déchiffré d'une conversation, tel que le voit un utilisateur donné.
 *
 * <p>Lire avec la session propre à l'utilisateur signifie que c'est Matrix qui décide de ce que
 * cet utilisateur a le droit de voir.
 */
public class GetRoomHistoryUseCase {

    private final MatrixGatewayPort matrixGateway;
    private final MatrixSessionService sessions;
    private final RoomMembershipService memberships;
    private final MessageProtectionService protection;

    /**
     * @param matrixGateway le homeserver à interroger
     * @param sessions      résout la session Matrix du lecteur
     * @param memberships   vérifie que le lecteur est bien dans le salon
     * @param protection    déchiffre les corps stockés
     */
    public GetRoomHistoryUseCase(MatrixGatewayPort matrixGateway,
                                 MatrixSessionService sessions,
                                 RoomMembershipService memberships,
                                 MessageProtectionService protection) {
        this.matrixGateway = matrixGateway;
        this.sessions = sessions;
        this.memberships = memberships;
        this.protection = protection;
    }

    /**
     * @param readerLocalpart l'utilisateur du chat qui demande l'historique
     * @param roomId          la conversation à lire
     * @param limit           le nombre maximum de messages à renvoyer
     * @return les messages en clair, du plus ancien au plus récent
     * @throws UnknownChatUserException     si le lecteur n'est pas un utilisateur autorisé
     * @throws RoomNotAccessibleException   si le lecteur n'a pas rejoint ce salon
     * @throws MatrixCommunicationException si le homeserver ne peut pas être interrogé
     */
    public List<ChatMessage> handle(String readerLocalpart, String roomId, int limit) {
        MatrixSession session = sessions.sessionOf(readerLocalpart);
        RoomId room = new RoomId(roomId);
        memberships.requireMembership(session, room);
        return matrixGateway.fetchHistory(session, room, limit).stream()
                .map(protection::reveal)
                .toList();
    }
}