package fr.poc.chat.adapter.domain.exception;

/**
 * Somebody asked the adapter to act as a user it is not allowed to impersonate.
 *
 * <p>This is the guard behind the {@code X-Chat-User} header: holding the service token lets a
 * caller reach the adapter, it does not let it pick an arbitrary identity.
 */
public class UnknownChatUserException extends ChatDomainException {

    /**
     * @param localpart the identity that was refused
     */
    public UnknownChatUserException(String localpart) {
        super("Unknown chat user: " + localpart);
    }
}
