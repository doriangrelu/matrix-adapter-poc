package fr.poc.chat.adapter.application.usecase;

import fr.poc.chat.adapter.domain.exception.MatrixCommunicationException;
import fr.poc.chat.adapter.domain.model.ChatUserCredentials;
import fr.poc.chat.adapter.domain.port.ChatUserDirectoryPort;
import fr.poc.chat.adapter.domain.port.MatrixGatewayPort;

import java.util.List;

/**
 * Makes sure every chat user exists on the homeserver.
 *
 * <p>Rooms are deliberately <em>not</em> provisioned: they are created by the users themselves, and
 * Matrix is the only place they live.
 *
 * <p>Registration is idempotent, so this runs at every boot and converges whether the homeserver is
 * brand new or already populated.
 */
public class ProvisionChatUsersUseCase {

    private final MatrixGatewayPort matrixGateway;
    private final ChatUserDirectoryPort userDirectory;

    /**
     * @param matrixGateway the homeserver to provision
     * @param userDirectory the users to create
     */
    public ProvisionChatUsersUseCase(MatrixGatewayPort matrixGateway, ChatUserDirectoryPort userDirectory) {
        this.matrixGateway = matrixGateway;
        this.userDirectory = userDirectory;
    }

    /**
     * @return the localparts of the provisioned users
     * @throws MatrixCommunicationException if the homeserver is unreachable; callers are expected
     *                                      to retry, since this typically means it is still
     *                                      starting
     */
    public List<String> handle() {
        List<ChatUserCredentials> users = userDirectory.findAll();
        for (ChatUserCredentials credentials : users) {
            matrixGateway.registerIfAbsent(credentials.localpart(), credentials.password());
        }
        return users.stream().map(ChatUserCredentials::localpart).toList();
    }
}
