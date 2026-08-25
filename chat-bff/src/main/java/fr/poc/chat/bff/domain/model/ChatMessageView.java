package fr.poc.chat.bff.domain.model;

import java.time.Instant;

/**
 * Un message tel que le front-end en a besoin.
 *
 * <p>Le BFF ne sait volontairement rien de Matrix : l'auteur est un simple nom d'utilisateur,
 * celui avec lequel la personne s'est connectée, pas un identifiant {@code @alice:localhost}.
 *
 * @param eventId l'identifiant attribué par le backend de chat, unique par message
 * @param roomId  la conversation à laquelle appartient le message
 * @param author  le nom d'utilisateur de l'auteur
 * @param body    le texte en clair
 * @param sentAt  la date à laquelle le backend a enregistré le message
 */
public record ChatMessageView(String eventId, String roomId, String author, String body, Instant sentAt) {

    /**
     * @throws IllegalArgumentException si le salon, l'auteur ou le corps manque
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