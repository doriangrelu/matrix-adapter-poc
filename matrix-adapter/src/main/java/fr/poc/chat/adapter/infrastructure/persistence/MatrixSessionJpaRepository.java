package fr.poc.chat.adapter.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data access to the persisted Matrix sessions.
 */
public interface MatrixSessionJpaRepository extends JpaRepository<MatrixSessionEntity, String> {
}
