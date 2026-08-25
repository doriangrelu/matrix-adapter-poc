package fr.poc.chat.adapter.infrastructure.persistence;

import fr.poc.chat.adapter.domain.model.MatrixSession;
import fr.poc.chat.adapter.domain.model.MatrixUserId;
import fr.poc.chat.adapter.domain.port.SessionStorePort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Keeps the Matrix sessions in the database, so that the adapter reuses the same encryption proxy
 * device across restarts and stays able to read what was exchanged before.
 */
@Repository
@Transactional
public class JpaSessionStore implements SessionStorePort {

    private final MatrixSessionJpaRepository repository;

    /**
     * @param repository Spring Data access to the {@code matrix_session} table
     */
    public JpaSessionStore(MatrixSessionJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<MatrixSession> findByLocalpart(String localpart) {
        return repository.findById(localpart).map(entity -> new MatrixSession(
                new MatrixUserId(entity.getUserId()),
                entity.getAccessToken(),
                entity.getDeviceId()));
    }

    @Override
    public void save(String localpart, MatrixSession session) {
        repository.save(new MatrixSessionEntity(
                localpart,
                session.userId().value(),
                session.accessToken(),
                session.deviceId()));
    }

    @Override
    public void evict(String localpart) {
        repository.deleteById(localpart);
    }
}
