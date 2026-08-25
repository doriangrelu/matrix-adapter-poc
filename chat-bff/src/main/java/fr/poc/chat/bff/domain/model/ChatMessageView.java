package fr.poc.chat.bff.domain.model;

import java.time.Instant;

/**
 * A message as the front-end needs it.
 *
 * <p>The BFF deliberately knows nothing of Matrix: the author is a plain user name, the one the
 * user logged in with, not a {@code @alice:localhost} identifier.
 *
 * @param eventId identifier assigned by the chat backend, unique per message
 * @param roomId  the conversation the message belongs to
 * @param author  the user name of the author
 * @param body    the clear text
 * @param sentAt  when the backend recorded the message
 */
public record ChatMessageView(String eventId, String roomId, String author, String body, Instant sentAt) {

    /**
     * @throws IllegalArgumentException if the room, the author or the body is missing
     */
    public ChatMessageView {
        if (roomId == null || roomId.isBlank()) {
            throw new IllegalArgumentException("A message requires a room");
        }
        if (author == null || author.isBlank()) {
            throw new IllegalArgumentException("A message requires an author");
        }
        if (body == null) {
            throw new IllegalArgumentException("A message requires a body");
        }
    }
}
