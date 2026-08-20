package fr.poc.chat.adapter.infrastructure.store;

import fr.poc.chat.adapter.domain.model.MatrixSession;
import fr.poc.chat.adapter.domain.port.SessionStorePort;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * POC grade session store: good enough for a single instance, to be replaced by Redis
 * (or an encrypted table) before anything serious.
 */
public class InMemorySessionStore implements SessionStorePort {

    private final Map<String, MatrixSession> sessions = new ConcurrentHashMap<>();

    @Override
    public Optional<MatrixSession> findByLocalpart(String localpart) {
        return Optional.ofNullable(sessions.get(localpart));
    }

    @Override
    public void save(String localpart, MatrixSession session) {
        sessions.put(localpart, session);
    }

    @Override
    public void evict(String localpart) {
        sessions.remove(localpart);
    }
}
