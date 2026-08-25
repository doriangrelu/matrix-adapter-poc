package fr.poc.chat.adapter.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Accès Spring Data aux sessions Matrix persistées.
 */
public interface MatrixSessionJpaRepository extends JpaRepository<MatrixSessionEntity, String> {
}