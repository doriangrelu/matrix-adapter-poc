package fr.poc.chat.adapter.domain.model;

/**
 * Credentials the adapter owns to impersonate a chat user on the homeserver.
 *
 * <p>These are Matrix credentials, unrelated to the ones the end user types on the BFF: the two
 * identity systems only meet through the localpart.
 *
 * @param localpart the Matrix localpart, e.g. {@code alice}
 * @param password  the Matrix password, held by the adapter alone
 */
public record ChatUserCredentials(String localpart, String password) {

    /**
     * @throws IllegalArgumentException if the localpart or the password is blank
     */
    public ChatUserCredentials {
        if (localpart == null || localpart.isBlank()) {
            throw new IllegalArgumentException("A credential requires a localpart");
        }
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("A credential requires a password");
        }
    }
}
