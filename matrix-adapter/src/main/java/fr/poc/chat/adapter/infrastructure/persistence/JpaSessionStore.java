package fr.poc.chat.adapter.infrastructure.persistence;

import fr.poc.chat.adapter.domain.model.MatrixSession;
import fr.poc.chat.adapter.domain.model.MatrixUserId;
import fr.poc.chat.adapter.domain.port.SessionStorePort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Conserve les sessions Matrix en base, afin que l'adapter réutilise la même identité de session
 * d'un redémarrage à l'autre au lieu d'en créer une nouvelle à chaque fois.
 */
@Repository
@Transactional
public class JpaSessionStore implements SessionStorePort {

    private final MatrixSessionJpaRepository repository;

    /**
     * @param repository l'accès Spring Data à la table {@code matrix_session}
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