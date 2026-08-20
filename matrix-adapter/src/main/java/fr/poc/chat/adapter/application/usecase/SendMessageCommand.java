package fr.poc.chat.adapter.application.usecase;

/**
 * Intent to publish a message, as handed over to {@link SendMessageUseCase}.
 *
 * <p>There is no room in the command: the POC has a single conversation, resolved by the
 * application layer, so a caller cannot aim at a room it was not meant to reach.
 *
 * @param authorLocalpart the chat user on whose behalf the adapter talks to Matrix
 * @param body            the clear text typed by the user
 */
public record SendMessageCommand(String authorLocalpart, String body) {

    /**
     * @throws IllegalArgumentException if the author is missing or the body is blank
     */
    public SendMessageCommand {
        if (authorLocalpart == null || authorLocalpart.isBlank()) {
            throw new IllegalArgumentException("An author is required");
        }
        if (body == null || body.isBlank()) {
            throw new IllegalArgumentException("An empty message cannot be sent");
        }
    }
}
