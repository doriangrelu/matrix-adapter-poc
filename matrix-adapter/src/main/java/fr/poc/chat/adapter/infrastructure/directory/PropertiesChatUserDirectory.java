package fr.poc.chat.adapter.infrastructure.directory;

import fr.poc.chat.adapter.domain.model.ChatUserCredentials;
import fr.poc.chat.adapter.domain.port.ChatUserDirectoryPort;
import fr.poc.chat.adapter.infrastructure.config.MatrixProperties;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Reads the chat users from the configuration. A real deployment would read them from a
 * user store and derive the Matrix credentials from an application password vault.
 */
public class PropertiesChatUserDirectory implements ChatUserDirectoryPort {

    private final Map<String, ChatUserCredentials> credentialsByLocalpart;

    /**
     * @param properties the configured accounts; declaration order is preserved, and a duplicate
     *                   localpart keeps its first definition
     */
    public PropertiesChatUserDirectory(MatrixProperties properties) {
        this.credentialsByLocalpart = properties.users().stream()
                .map(user -> new ChatUserCredentials(user.localpart(), user.password()))
                .collect(Collectors.toMap(ChatUserCredentials::localpart,
                        Function.identity(),
                        (first, second) -> first,
                        LinkedHashMap::new));
    }

    @Override
    public Optional<ChatUserCredentials> findByLocalpart(String localpart) {
        return Optional.ofNullable(credentialsByLocalpart.get(localpart));
    }

    @Override
    public List<ChatUserCredentials> findAll() {
        return List.copyOf(credentialsByLocalpart.values());
    }
}
