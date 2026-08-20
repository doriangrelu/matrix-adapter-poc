package fr.poc.chat.adapter.application.usecase;

import fr.poc.chat.adapter.application.service.MatrixSessionService;
import fr.poc.chat.adapter.application.service.RoomDirectoryService;
import fr.poc.chat.adapter.domain.exception.MatrixCommunicationException;
import fr.poc.chat.adapter.domain.model.ChatUserCredentials;
import fr.poc.chat.adapter.domain.model.MatrixSession;
import fr.poc.chat.adapter.domain.model.RoomId;
import fr.poc.chat.adapter.domain.port.ChatUserDirectoryPort;
import fr.poc.chat.adapter.domain.port.MatrixGatewayPort;

import java.util.Optional;

/**
 * Makes the homeserver ready for the POC: every chat user exists, the shared room exists and
 * everyone has joined it.
 *
 * <p>Every step is idempotent, so this runs at every boot and converges whether the homeserver is
 * brand new or already populated. It is the reason no manual {@code register_new_matrix_user} step
 * is needed to try the POC out.
 */
public class ProvisionChatSpaceUseCase {

    private final MatrixGatewayPort matrixGateway;
    private final ChatUserDirectoryPort userDirectory;
    private final MatrixSessionService sessions;
    private final RoomDirectoryService rooms;
    private final String roomAliasLocalpart;
    private final String roomDisplayName;
    private final String ownerLocalpart;

    /**
     * @param matrixGateway      the homeserver to provision
     * @param userDirectory      the users to create
     * @param sessions           opens the sessions needed to create and join
     * @param rooms              resolves and caches the conversation
     * @param roomAliasLocalpart the local part of the room alias, e.g. {@code poc-chat}
     * @param roomDisplayName    the human readable name of the room
     * @param ownerLocalpart     the user creating the room if it does not exist yet
     */
    public ProvisionChatSpaceUseCase(MatrixGatewayPort matrixGateway,
                                     ChatUserDirectoryPort userDirectory,
                                     MatrixSessionService sessions,
                                     RoomDirectoryService rooms,
                                     String roomAliasLocalpart,
                                     String roomDisplayName,
                                     String ownerLocalpart) {
        this.matrixGateway = matrixGateway;
        this.userDirectory = userDirectory;
        this.sessions = sessions;
        this.rooms = rooms;
        this.roomAliasLocalpart = roomAliasLocalpart;
        this.roomDisplayName = roomDisplayName;
        this.ownerLocalpart = ownerLocalpart;
    }

    /**
     * Registers the users, creates the room if its alias is free, then joins everyone.
     *
     * @return the room backing the conversation
     * @throws MatrixCommunicationException if the homeserver is unreachable or refuses a step;
     *                                      callers are expected to retry, since this typically
     *                                      means Synapse is still starting
     */
    public RoomId handle() {
        for (ChatUserCredentials credentials : userDirectory.findAll()) {
            matrixGateway.registerIfAbsent(credentials.localpart(), credentials.password());
        }

        MatrixSession owner = sessions.sessionOf(ownerLocalpart);
        Optional<RoomId> existing = matrixGateway.resolveAlias(rooms.fullAlias());
        RoomId room = existing.orElseGet(() -> matrixGateway.createRoom(owner, roomAliasLocalpart, roomDisplayName));
        rooms.remember(room);

        for (ChatUserCredentials credentials : userDirectory.findAll()) {
            matrixGateway.join(sessions.sessionOf(credentials.localpart()), room);
        }
        return room;
    }
}
