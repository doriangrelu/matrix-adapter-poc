package fr.poc.chat.bff.domain.model;

import java.time.Instant;

/**
 * A message as the front-end needs it.
 *
 * <p>The BFF deliberately knows nothing of Matrix: the author is a plain user name, the one the
 * user logged in with, not a {@code @alice:localhost} identifier.
 *
 * @param eventId the identifier assigned by the chat backend, unique per message
 * @param author  the user name of the author
 * @param body    the clear text
 * @param sentAt  when the backend recorded the message
 */
public record ChatMessageView(String eventId, String author, String body, Instant sentAt) {

    /**
     * @throws IllegalArgumentException if the author is blank or the body is missing
     */
    public ChatMessageView {
        if (author == null || author.isBlank()) {
            throw new IllegalArgumentException("A message requires an author");
        }
        if (body == null) {
            throw new IllegalArgumentException("A message requires a body");
        }
    }
}
