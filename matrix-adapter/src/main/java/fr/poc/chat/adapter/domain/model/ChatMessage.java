package fr.poc.chat.adapter.domain.model;

import java.time.Instant;

/**
 * Un message tel que le reste de la plateforme le connaît : ici, le corps est toujours en clair.
 *
 * <p>Le chiffrement n'existe qu'entre l'adapter et le homeserver. Un {@code ChatMessage} est donc
 * ce qui entre dans l'adapter et ce qui en sort, jamais ce que stocke Synapse. Son pendant chiffré
 * est {@link RoomEvent}.
 *
 * @param eventId l'identifiant que le homeserver a attribué à l'événement
 * @param roomId  la conversation à laquelle appartient le message
 * @param sender  l'identité Matrix qui l'a écrit
 * @param body    le texte en clair
 * @param sentAt  la date à laquelle le homeserver l'a reçu
 */
public record ChatMessage(String eventId, RoomId roomId, MatrixUserId sender, String body, Instant sentAt) {

    /**
     * @throws IllegalArgumentException si le salon, l'auteur ou le corps manque
     */
    public ChatMessage {
        if (roomId == null) {
            throw new IllegalArgumentException("A message requires a room");
        }
        if (sender == null) {
            throw new IllegalArgumentException("A message requires a sender");
        }
        if (body == null) {
            throw new IllegalArgumentException("A message requires a body");
        }
    }
}