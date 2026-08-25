package fr.poc.chat.adapter.application.usecase;

import fr.poc.chat.adapter.domain.exception.MatrixCommunicationException;
import fr.poc.chat.adapter.domain.model.ChatUserCredentials;
import fr.poc.chat.adapter.domain.port.ChatUserDirectoryPort;
import fr.poc.chat.adapter.domain.port.MatrixGatewayPort;

import java.util.List;

/**
 * S'assure que chaque utilisateur du chat existe bien sur le homeserver.
 *
 * <p>Les salons ne sont volontairement <em>pas</em> provisionnés : ils sont créés par les
 * utilisateurs eux-mêmes, et Matrix est le seul endroit où ils vivent.
 *
 * <p>L'enregistrement est idempotent : cette opération tourne à chaque démarrage et converge, que
 * le homeserver soit vierge ou déjà peuplé.
 */
public class ProvisionChatUsersUseCase {

    private final MatrixGatewayPort matrixGateway;
    private final ChatUserDirectoryPort userDirectory;

    /**
     * @param matrixGateway le homeserver à provisionner
     * @param userDirectory les utilisateurs à créer
     */
    public ProvisionChatUsersUseCase(MatrixGatewayPort matrixGateway, ChatUserDirectoryPort userDirectory) {
        this.matrixGateway = matrixGateway;
        this.userDirectory = userDirectory;
    }

    /**
     * @return les parties locales des utilisateurs provisionnés
     * @throws MatrixCommunicationException si le homeserver est injoignable ; les appelants sont
     *                                      censés réessayer, cela signifiant en général qu'il est
     *                                      encore en train de démarrer
     */
    public List<String> handle() {
        List<ChatUserCredentials> users = userDirectory.findAll();
        for (ChatUserCredentials credentials : users) {
            matrixGateway.registerIfAbsent(credentials.localpart(), credentials.password());
        }
        return users.stream().map(ChatUserCredentials::localpart).toList();
    }
}