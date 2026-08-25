package fr.poc.chat.adapter.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Accès Spring Data aux curseurs de synchronisation.
 */
public interface SyncCursorJpaRepository extends JpaRepository<SyncCursorEntity, String> {
}