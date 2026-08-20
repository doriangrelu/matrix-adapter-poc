package fr.poc.chat.adapter.domain.model;

import java.time.Instant;

/**
 * A chat message as the rest of the platform knows it: the body is always in clear text here.
 *
 * <p>Encryption exists only between the adapter and the homeserver, so a {@code ChatMessage} is
 * what enters the adapter and what comes out of it, never what Synapse stores. Its ciphered
 * counterpart is {@link RoomEvent}.
 *
 * @param eventId the identifier the homeserver assigned to the event
 * @param roomId  the conversation the message belongs to
 * @param sender  the Matrix identity that authored it
 * @param body    the clear text
 * @param sentAt  when the homeserver received it
 */
public record ChatMessage(String eventId, RoomId roomId, MatrixUserId sender, String body, Instant sentAt) {

    /**
     * @throws IllegalArgumentException if the room, the sender or the body is missing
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
