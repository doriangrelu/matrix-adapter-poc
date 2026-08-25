package fr.poc.chat.adapter.application.usecase;

/**
 * Intention de publier un message, telle qu'elle est transmise à {@link SendMessageUseCase}.
 *
 * @param authorLocalpart l'utilisateur du chat au nom duquel l'adapter s'adresse à Matrix
 * @param roomId          la conversation dans laquelle publier
 * @param body            le texte en clair saisi par l'utilisateur
 */
public record SendMessageCommand(String authorLocalpart, String roomId, String body) {

    /**
     * @throws IllegalArgumentException si l'auteur ou le salon manque, ou si le corps est vide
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