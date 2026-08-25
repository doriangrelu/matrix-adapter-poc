package fr.poc.chat.adapter.application.usecase;

/**
 * Intent to publish a message, as handed over to {@link SendMessageUseCase}.
 *
 * @param authorLocalpart the chat user on whose behalf the adapter talks to Matrix
 * @param roomId          the conversation to publish in
 * @param body            the clear text typed by the user
 */
public record SendMessageCommand(String authorLocalpart, String roomId, String body) {

    /**
     * @throws IllegalArgumentException if the author or the room is missing, or the body is blank
     */
    public SendMessageCommand {
        if (authorLocalpart == null || authorLocalpart.isBlank()) {
            throw new IllegalArgumentException("An author is required");
        }
        if (roomId == null || roomId.isBlank()) {
            throw new IllegalArgumentException("A room is required");
        }
        if (body == null || body.isBlank()) {
            throw new IllegalArgumentException("An empty message cannot be sent");
        }
    }
}
