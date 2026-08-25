package fr.poc.chat.adapter.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data access to the sync cursors.
 */
public interface SyncCursorJpaRepository extends JpaRepository<SyncCursorEntity, String> {
}
