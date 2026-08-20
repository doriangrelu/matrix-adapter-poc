package fr.poc.chat.adapter.domain.model;

import java.time.Instant;

/**
 * A raw {@code m.room.message} event as the homeserver stores it: its body is still the ciphertext
 * the adapter produced.
 *
 * <p>The type deliberately differs from {@link ChatMessage} so that the compiler keeps track of
 * what has been deciphered and what has not; only
 * {@code fr.poc.chat.adapter.application.service.MessageProtectionService} turns one into the
 * other.
 *
 * @param eventId    the identifier the homeserver assigned to the event
 * @param roomId     the conversation the event belongs to
 * @param sender     the Matrix identity that authored it
 * @param storedBody the body exactly as stored, normally a ciphertext
 * @param sentAt     when the homeserver received it
 */
public record RoomEvent(String eventId, RoomId roomId, MatrixUserId sender, String storedBody, Instant sentAt) {
}
