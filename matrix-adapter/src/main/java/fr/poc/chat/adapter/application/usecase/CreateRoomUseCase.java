package fr.poc.chat.adapter.application.usecase;

import fr.poc.chat.adapter.application.service.MatrixSessionService;
import fr.poc.chat.adapter.domain.exception.MatrixCommunicationException;
import fr.poc.chat.adapter.domain.exception.UnknownChatUserException;
import fr.poc.chat.adapter.domain.model.ChatRoom;
import fr.poc.chat.adapter.domain.port.ChatUserDirectoryPort;
import fr.poc.chat.adapter.domain.port.MatrixGatewayPort;

import java.util.List;

/**
 * Creates a conversation owned by a user and invites the given chat users.
 *
 * <p>The room only exists on the homeserver: the adapter keeps no room table of its own. Its
 * messages are protected by the adapter's own cipher, room by room being irrelevant to that.
 */
public class CreateRoomUseCase {

    private final MatrixGatewayPort matrixGateway;
    private final MatrixSessionService sessions;
    private final ChatUserDirectoryPort userDirectory;
    private final String serverName;

    /**
     * @param matrixGateway the homeserver creating the room
     * @param sessions      resolves the creator's Matrix session
     * @param userDirectory checks that the invited users exist before Matrix is asked
     * @param serverName    Matrix server name, to build the fully qualified identities to invite
     */
    public CreateRoomUseCase(MatrixGatewayPort matrixGateway,
                             MatrixSessionService sessions,
                             ChatUserDirectoryPort userDirectory,
                             String serverName) {
        this.matrixGateway = matrixGateway;
        this.sessions = sessions;
        this.userDirectory = userDirectory;
        this.serverName = serverName;
    }

    /**
     * @param creatorLocalpart the chat user creating the room
     * @param name             the display name of the room
     * @param inviteLocalparts the chat users to invite, possibly empty
     * @return the created room
     * @throws UnknownChatUserException     if the creator or one of the invited users is unknown
     * @throws MatrixCommunicationException if the homeserver refuses the creation
     * @throws IllegalArgumentException     if the name is blank
     */
    public ChatRoom handle(String creatorLocalpart, String name, List<String> inviteLocalparts) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("A room requires a name");
        }
        List<String> invitees = inviteLocalparts == null ? List.<String>of() : inviteLocalparts.stream()
                .filter(localpart -> !localpart.isBlank())
                .filter(localpart -> !localpart.equals(creatorLocalpart))
                .map(this::requireKnownUser)
                .toList();
        return matrixGateway.createRoom(sessions.sessionOf(creatorLocalpart), name.strip(), invitees);
    }

    private String requireKnownUser(String localpart) {
        return userDirectory.findByLocalpart(localpart)
                .map(credentials -> "@" + credentials.localpart() + ":" + serverName)
                .orElseThrow(() -> new UnknownChatUserException(localpart));
    }
}
