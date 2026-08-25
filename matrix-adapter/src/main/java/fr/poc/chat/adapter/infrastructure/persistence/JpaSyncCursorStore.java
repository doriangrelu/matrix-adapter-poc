package fr.poc.chat.adapter.infrastructure.persistence;

import fr.poc.chat.adapter.domain.port.SyncCursorStorePort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Conserve les curseurs de synchronisation en base, afin qu'un redémarrage reprenne la timeline là
 * où elle s'était arrêtée.
 */
@Repository
@Transactional
public class JpaSyncCursorStore implements SyncCursorStorePort {

    private final SyncCursorJpaRepository repository;

    /**
     * @param repository l'accès Spring Data à la table {@code sync_cursor}
     */
    public JpaSyncCursorStore(SyncCursorJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<String> findByLocalpart(String localpart) {
        return repository.findById(localpart).map(SyncCursorEntity::getNextBatch);
    }

    @Override
    public void save(String localpart, String nextBatch) {
        if (nextBatch == null) {
            return;
        }
        repository.findById(localpart)
                .map(existing -> {
                    existing.setNextBatch(nextBatch);
                    return existing;
                })
                .orElseGet(() -> repository.save(new SyncCursorEntity(localpart, nextBatch)));
    }
}