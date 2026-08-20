package fr.poc.chat.adapter.domain.model;

/**
 * Internal Matrix room identifier, e.g. {@code !AbCdEf:localhost}.
 *
 * <p>It is opaque and assigned by the homeserver: the human readable alias
 * ({@code #poc-chat:localhost}) only exists to look it up once, at provisioning time.
 *
 * @param value the identifier as the homeserver assigned it
 */
public record RoomId(String value) {

    /**
     * @throws IllegalArgumentException if the identifier is blank
     */
    public RoomId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("A room id cannot be blank");
        }
    }
}
