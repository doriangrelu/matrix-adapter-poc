package fr.poc.chat.adapter.domain.port;

import fr.poc.chat.adapter.domain.model.ChatUserCredentials;

import java.util.List;
import java.util.Optional;

/**
 * Driven port exposing the chat users the adapter is allowed to impersonate.
 *
 * <p>It doubles as an allow-list: a caller asking to act as somebody the directory does not know
 * is refused, which is what keeps the {@code X-Chat-User} header from being a free-form identity.
 */
public interface ChatUserDirectoryPort {

    /**
     * @param localpart the Matrix localpart to look up
     * @return the credentials to impersonate that user, or {@link Optional#empty()} if unknown
     */
    Optional<ChatUserCredentials> findByLocalpart(String localpart);

    /**
     * Returns every known user, relay account included; used at boot to provision the homeserver.
     *
     * @return the credentials of all known users, in declaration order
     */
    List<ChatUserCredentials> findAll();
}
