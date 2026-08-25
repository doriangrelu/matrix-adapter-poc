package fr.poc.chat.adapter.domain.model;

/**
 * Identifiants que l'adapter détient pour agir au nom d'un utilisateur du chat sur le homeserver.
 *
 * <p>Ce sont des identifiants Matrix, sans rapport avec ceux que l'utilisateur saisit sur le BFF :
 * les deux systèmes d'identité ne se rejoignent que par la partie locale.
 *
 * @param localpart la partie locale Matrix, par exemple {@code alice}
 * @param password  le mot de passe Matrix, détenu par le seul adapter
 */
public record ChatUserCredentials(String localpart, String password) {

    /**
     * @throws IllegalArgumentException si la partie locale ou le mot de passe est vide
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