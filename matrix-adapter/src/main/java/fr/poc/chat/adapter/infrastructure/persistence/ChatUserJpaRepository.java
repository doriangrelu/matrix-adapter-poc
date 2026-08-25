package fr.poc.chat.adapter.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data access to the chat users.
 */
public interface ChatUserJpaRepository extends JpaRepository<ChatUserEntity, String> {
}
