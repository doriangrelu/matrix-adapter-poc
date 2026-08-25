package fr.poc.chat.adapter.domain.model;

/**
 * Identifiant interne d'un salon Matrix, par exemple {@code !AbCdEf:localhost}.
 *
 * <p>Il est opaque et attribué par le homeserver : le nom lisible du salon vit dans son état
 * Matrix, jamais dans cet identifiant.
 *
 * @param value l'identifiant tel que le homeserver l'a attribué
 */
public record RoomId(String value) {

    /**
     * @throws IllegalArgumentException si l'identifiant est vide
     */
    public RoomId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("A room id cannot be blank");
        }
    }
}