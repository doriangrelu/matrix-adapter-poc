package fr.poc.chat.adapter.application.usecase;

import fr.poc.chat.adapter.application.service.MatrixSessionService;
import fr.poc.chat.adapter.application.service.RoomMembershipService;
import fr.poc.chat.adapter.domain.exception.MatrixCommunicationException;
import fr.poc.chat.adapter.domain.exception.UnknownChatUserException;
import fr.poc.chat.adapter.domain.model.ChatRoom;

import java.util.List;

/**
 * Liste les conversations d'un utilisateur, telles que Matrix les connaît.
 */
public class ListUserRoomsUseCase {

    private final MatrixSessionService sessions;
    private final RoomMembershipService memberships;

    /**
     * @param sessions    résout la session Matrix de l'utilisateur
     * @param memberships interroge le homeserver sur les salons rejoints
     */
    public ListUserRoomsUseCase(MatrixSessionService sessions, RoomMembershipService memberships) {
        this.sessions = sessions;
        this.memberships = memberships;
    }

    /**
     * @param localpart l'utilisateur du chat qui interroge
     * @return les salons qu'il a rejoints, triés par nom
     * @throws UnknownChatUserException     si l'utilisateur n'est pas autorisé
     * @throws MatrixCommunicationException si le homeserver ne peut pas être interrogé
     */
    public List<ChatRoom> handle(String localpart) {
        return memberships.roomsOf(sessions.sessionOf(localpart));
    }
}