package fr.poc.chat.adapter.domain.model;

import java.time.Instant;

/**
 * Un événement {@code m.room.message} brut, tel que le homeserver le stocke : son corps est encore
 * le chiffré produit par l'adapter.
 *
 * <p>Le type diffère volontairement de {@link ChatMessage} pour que le compilateur suive ce qui a
 * été déchiffré et ce qui ne l'a pas été ; seul
 * {@code fr.poc.chat.adapter.application.service.MessageProtectionService} passe de l'un à l'autre.
 *
 * @param eventId    l'identifiant que le homeserver a attribué à l'événement
 * @param roomId     la conversation à laquelle appartient l'événement
 * @param sender     l'identité Matrix qui l'a écrit
 * @param storedBody le corps exactement tel qu'il est stocké, normalement un chiffré
 * @param sentAt     la date à laquelle le homeserver l'a reçu
 */
public record RoomEvent(String eventId, RoomId roomId, MatrixUserId sender, String storedBody, Instant sentAt) {
}