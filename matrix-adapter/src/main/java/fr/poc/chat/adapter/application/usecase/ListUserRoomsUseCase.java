package fr.poc.chat.adapter.application.usecase;

import fr.poc.chat.adapter.application.service.MatrixSessionService;
import fr.poc.chat.adapter.application.service.RoomMembershipService;
import fr.poc.chat.adapter.domain.exception.MatrixCommunicationException;
import fr.poc.chat.adapter.domain.exception.UnknownChatUserException;
import fr.poc.chat.adapter.domain.model.ChatRoom;

import java.util.List;

/**
 * Lists the conversations of a user, as Matrix knows them.
 */
public class ListUserRoomsUseCase {

    private final MatrixSessionService sessions;
    private final RoomMembershipService memberships;

    /**
     * @param sessions    resolves the user's Matrix session
     * @param memberships asks the homeserver for the joined rooms
     */
    public ListUserRoomsUseCase(MatrixSessionService sessions, RoomMembershipService memberships) {
        this.sessions = sessions;
        this.memberships = memberships;
    }

    /**
     * @param localpart the chat user asking
     * @return the rooms that user has joined, ordered by name
     * @throws UnknownChatUserException     if the user is not an authorised chat user
     * @throws MatrixCommunicationException if the homeserver cannot be read
     */
    public List<ChatRoom> handle(String localpart) {
        return memberships.roomsOf(sessions.sessionOf(localpart));
    }
}
