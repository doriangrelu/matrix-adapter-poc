package fr.poc.chat.adapter.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Accès Spring Data aux utilisateurs du chat.
 */
public interface ChatUserJpaRepository extends JpaRepository<ChatUserEntity, String> {
}