package fr.poc.chat.adapter.domain.model;

/**
 * Fully qualified Matrix user identifier, e.g. {@code @alice:localhost}.
 *
 * @param value the identifier as the homeserver spells it, localpart and domain included
 */
public record MatrixUserId(String value) {

    /**
     * @throws IllegalArgumentException if the identifier is blank
     */
    public MatrixUserId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("A matrix user id cannot be blank");
        }
    }

    /**
     * Returns the part identifying the user inside its homeserver, without the leading
     * {@code @} nor the domain: {@code @alice:localhost} yields {@code alice}.
     *
     * <p>That localpart is the only identity the BFF and the browsers ever manipulate.
     *
     * @return the localpart of this identifier
     */
    public String localpart() {
        int separator = value.indexOf(':');
        String withoutDomain = separator > 0 ? value.substring(0, separator) : value;
        return withoutDomain.startsWith("@") ? withoutDomain.substring(1) : withoutDomain;
    }
}
