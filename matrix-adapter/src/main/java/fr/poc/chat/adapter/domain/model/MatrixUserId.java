package fr.poc.chat.adapter.domain.model;

/**
 * Identifiant Matrix pleinement qualifié d'un utilisateur, par exemple {@code @alice:localhost}.
 *
 * @param value l'identifiant tel que l'écrit le homeserver, partie locale et domaine compris
 */
public record MatrixUserId(String value) {

    /**
     * @throws IllegalArgumentException si l'identifiant est vide
     */
    public MatrixUserId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("A matrix user id cannot be blank");
        }
    }

    /**
     * Renvoie la partie qui identifie l'utilisateur au sein de son homeserver, sans le {@code @}
     * initial ni le domaine : {@code @alice:localhost} donne {@code alice}.
     *
     * <p>Cette partie locale est la seule identité que manipulent le BFF et les navigateurs.
     *
     * @return la partie locale de cet identifiant
     */
    public String localpart() {
        int separator = value.indexOf(':');
        String withoutDomain = separator > 0 ? value.substring(0, separator) : value;
        return withoutDomain.startsWith("@") ? withoutDomain.substring(1) : withoutDomain;
    }
}