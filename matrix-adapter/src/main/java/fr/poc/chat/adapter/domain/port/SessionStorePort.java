package fr.poc.chat.adapter.domain.port;

import fr.poc.chat.adapter.domain.model.MatrixSession;

import java.util.Optional;

/**
 * Driven port keeping the Matrix sessions the adapter opened, so that one login serves many
 * messages.
 */
public interface SessionStorePort {

    /**
     * @param localpart the Matrix localpart of the chat user
     * @return the session held for that user, or {@link Optional#empty()} if none is open
     */
    Optional<MatrixSession> findByLocalpart(String localpart);

    /**
     * Stores the session of a user, replacing any previous one.
     *
     * @param localpart the Matrix localpart of the chat user
     * @param session   the freshly opened session
     */
    void save(String localpart, MatrixSession session);

    /**
     * Forgets the session of a user, typically because the homeserver invalidated its token; the
     * next call needing it will log in again.
     *
     * @param localpart the Matrix localpart of the chat user
     */
    void evict(String localpart);
}
