package fr.poc.chat.adapter.application.usecase;

import fr.poc.chat.adapter.application.service.MatrixSessionService;
import fr.poc.chat.adapter.domain.exception.MatrixCommunicationException;
import fr.poc.chat.adapter.domain.exception.UnknownChatUserException;
import fr.poc.chat.adapter.domain.model.ChatRoom;
import fr.poc.chat.adapter.domain.port.ChatUserDirectoryPort;
import fr.poc.chat.adapter.domain.port.MatrixGatewayPort;

import java.util.List;

/**
 * Crée une conversation appartenant à un utilisateur et y invite les utilisateurs du chat
 * indiqués.
 *
 * <p>Le salon n'existe que sur le homeserver : l'adapter ne tient aucune table de salons. Ses
 * messages sont protégés par le chiffrement propre à l'adapter, ce qui ne dépend pas du salon.
 */
public class CreateRoomUseCase {

    private final MatrixGatewayPort matrixGateway;
    private final MatrixSessionService sessions;
    private final ChatUserDirectoryPort userDirectory;
    private final String serverName;

    /**
     * @param matrixGateway le homeserver qui crée le salon
     * @param sessions      résout la session Matrix du créateur
     * @param userDirectory vérifie que les utilisateurs invités existent avant d'interroger Matrix
     * @param serverName    nom du serveur Matrix, pour construire les identités à inviter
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
     * @param creatorLocalpart l'utilisateur du chat qui crée le salon
     * @param name             le nom affiché du salon
     * @param inviteLocalparts les utilisateurs du chat à inviter, éventuellement aucun
     * @return le salon créé
     * @throws UnknownChatUserException     si le créateur ou l'un des invités est inconnu
     * @throws MatrixCommunicationException si le homeserver refuse la création
     * @throws IllegalArgumentException     si le nom est vide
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