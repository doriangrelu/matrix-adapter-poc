package fr.poc.chat.adapter.infrastructure.persistence;

import fr.poc.chat.adapter.domain.model.ChatUserCredentials;
import fr.poc.chat.adapter.domain.port.ChatUserDirectoryPort;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Reads the chat users from the database.
 */
@Repository
@Transactional(readOnly = true)
public class JpaChatUserDirectory implements ChatUserDirectoryPort {

    private final ChatUserJpaRepository repository;

    /**
     * @param repository Spring Data access to the {@code chat_user} table
     */
    public JpaChatUserDirectory(ChatUserJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<ChatUserCredentials> findByLocalpart(String localpart) {
        return repository.findById(localpart).map(JpaChatUserDirectory::toDomain);
    }

    @Override
    public List<ChatUserCredentials> findAll() {
        return repository.findAll(Sort.by("localpart")).stream()
                .map(JpaChatUserDirectory::toDomain)
                .toList();
    }

    private static ChatUserCredentials toDomain(ChatUserEntity entity) {
        return new ChatUserCredentials(entity.getLocalpart(), entity.getMatrixPassword());
    }
}
