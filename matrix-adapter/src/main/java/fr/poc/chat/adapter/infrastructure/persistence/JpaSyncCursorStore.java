package fr.poc.chat.adapter.infrastructure.persistence;

import fr.poc.chat.adapter.domain.port.SyncCursorStorePort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Keeps the sync cursors in the database, so a restart resumes the timeline where it stopped.
 */
@Repository
@Transactional
public class JpaSyncCursorStore implements SyncCursorStorePort {

    private final SyncCursorJpaRepository repository;

    /**
     * @param repository Spring Data access to the {@code sync_cursor} table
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
