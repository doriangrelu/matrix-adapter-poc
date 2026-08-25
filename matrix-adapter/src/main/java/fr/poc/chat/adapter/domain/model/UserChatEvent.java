package fr.poc.chat.adapter.domain.model;

/**
 * Un message associé à l'utilisateur du chat auquel il est destiné.
 *
 * <p>L'adapter draine une timeline par utilisateur : un événement est donc émis une fois par
 * destinataire. Le destinataire n'est pas une indication de routage qu'il faudrait croire sur
 * parole, c'est la synchronisation Matrix dont le message est sorti — autrement dit, le homeserver
 * a déjà décidé que cet utilisateur avait le droit de le voir.
 *
 * @param recipientLocalpart l'utilisateur du chat dans la timeline duquel le message est apparu
 * @param message            le message lui-même, en clair
 */
public record UserChatEvent(String recipientLocalpart, ChatMessage message) {

    /**
     * @throws IllegalArgumentException si le destinataire ou le message manque
     */
    public UserChatEvent {
        if (recipientLocalpart == null || recipientLocalpart.isBlank()) {
            throw new IllegalArgumentException("An event requires a recipient");
        }
        if (message == null) {
            throw new IllegalArgumentException("An event requires a message");
        }
    }
}