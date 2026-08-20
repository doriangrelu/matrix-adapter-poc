package fr.poc.chat.adapter.application.service;

import fr.poc.chat.adapter.domain.exception.MatrixCommunicationException;
import fr.poc.chat.adapter.domain.exception.UnknownChatUserException;
import fr.poc.chat.adapter.domain.model.ChatUserCredentials;
import fr.poc.chat.adapter.domain.model.MatrixSession;
import fr.poc.chat.adapter.domain.port.ChatUserDirectoryPort;
import fr.poc.chat.adapter.domain.port.MatrixGatewayPort;
import fr.poc.chat.adapter.domain.port.SessionStorePort;

/**
 * Application service: opens and caches the Matrix session of a chat user.
 *
 * <p>Sending a message, reading the history, relaying the timeline and provisioning the homeserver
 * all need an authenticated session. Since a use case must never call another use case, that
 * shared step is factored out here instead of being duplicated or chained.
 */
public class MatrixSessionService {

    private final MatrixGatewayPort matrixGateway;
    private final SessionStorePort sessionStore;
    private final ChatUserDirectoryPort userDirectory;

    /**
     * @param matrixGateway the homeserver this service logs into
     * @param sessionStore  where opened sessions are kept
     * @param userDirectory the users the adapter may impersonate
     */
    public MatrixSessionService(MatrixGatewayPort matrixGateway,
                                SessionStorePort sessionStore,
                                ChatUserDirectoryPort userDirectory) {
        this.matrixGateway = matrixGateway;
        this.sessionStore = sessionStore;
        this.userDirectory = userDirectory;
    }

    /**
     * Returns the session of a chat user, opening one on first use.
     *
     * @param localpart the Matrix localpart to act as
     * @return a usable session
     * @throws UnknownChatUserException     if the directory does not know that user, which is how
     *                                      an unauthorised {@code X-Chat-User} is rejected
     * @throws MatrixCommunicationException if the homeserver refuses the login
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
