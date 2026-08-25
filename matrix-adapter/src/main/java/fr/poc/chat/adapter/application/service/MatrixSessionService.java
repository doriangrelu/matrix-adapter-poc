package fr.poc.chat.adapter.application.service;

import fr.poc.chat.adapter.domain.exception.MatrixCommunicationException;
import fr.poc.chat.adapter.domain.exception.UnknownChatUserException;
import fr.poc.chat.adapter.domain.model.ChatUserCredentials;
import fr.poc.chat.adapter.domain.model.MatrixSession;
import fr.poc.chat.adapter.domain.port.ChatUserDirectoryPort;
import fr.poc.chat.adapter.domain.port.MatrixGatewayPort;
import fr.poc.chat.adapter.domain.port.SessionStorePort;

/**
 * Service applicatif : ouvre et conserve la session Matrix d'un utilisateur du chat.
 *
 * <p>Envoyer un message, lire l'historique, relayer la timeline et provisionner le homeserver ont
 * tous besoin d'une session authentifiée. Comme un use case ne doit jamais en appeler un autre,
 * cette étape commune est factorisée ici plutôt que dupliquée ou chaînée.
 */
public class MatrixSessionService {

    private final MatrixGatewayPort matrixGateway;
    private final SessionStorePort sessionStore;
    private final ChatUserDirectoryPort userDirectory;

    /**
     * @param matrixGateway le homeserver auprès duquel ce service se connecte
     * @param sessionStore  l'endroit où sont conservées les sessions ouvertes
     * @param userDirectory les utilisateurs que l'adapter a le droit d'incarner
     */
    public MatrixSessionService(MatrixGatewayPort matrixGateway,
                                SessionStorePort sessionStore,
                                ChatUserDirectoryPort userDirectory) {
        this.matrixGateway = matrixGateway;
        this.sessionStore = sessionStore;
        this.userDirectory = userDirectory;
    }

    /**
     * Renvoie la session d'un utilisateur du chat, en en ouvrant une au premier usage.
     *
     * @param localpart la partie locale Matrix sous laquelle agir
     * @return une session utilisable
     * @throws UnknownChatUserException     si l'annuaire ne connaît pas cet utilisateur, ce qui est
     *                                      la façon dont un {@code X-Chat-User} non autorisé est
     *                                      rejeté
     * @throws MatrixCommunicationException si le homeserver refuse la connexion
     */
    public MatrixSession sessionOf(String localpart) {
        return sessionStore.findByLocalpart(localpart).orElseGet(() -> openSession(localpart));
    }

    private MatrixSession openSession(String localpart) {
        ChatUserCredentials credentials = userDirectory.findByLocalpart(localpart)
                .orElseThrow(() -> new UnknownChatUserException(localpart));
        MatrixSession session = matrixGateway.login(credentials.localpart(), credentials.password())
                .orElseThrow(() -> new MatrixCommunicationException("Login rejected for " + localpart));
        sessionStore.save(localpart, session);
        return session;
    }
}