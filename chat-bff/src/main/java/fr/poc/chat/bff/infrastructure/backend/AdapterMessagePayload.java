package fr.poc.chat.bff.infrastructure.backend;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import fr.poc.chat.bff.domain.model.ChatMessageView;

import java.time.Instant;

/**
 * Format de transport partagé par les réponses REST et le flux d'événements de l'adapter.
 *
 * <p>C'est la frontière anti-corruption du BFF : les champs teintés de Matrix s'arrêtent ici, et
 * {@link #toDomain()} ne conserve que ce dont le front-end a besoin.
 *
 * @param recipient       l'utilisateur de la timeline duquel le message provient ; renseigné
 *                        uniquement sur les événements du flux, {@code null} sur les réponses REST
 * @param eventId         l'identifiant attribué par le backend de chat
 * @param roomId          la conversation à laquelle appartient le message
 * @param sender          l'identité Matrix pleinement qualifiée, ignorée par le BFF
 * @param senderLocalpart le nom d'utilisateur de l'auteur
 * @param body            le texte en clair
 * @param sentAt          la date, en millisecondes depuis l'epoch, à laquelle le backend l'a enregistré
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record AdapterMessagePayload(String recipient,
                                    String eventId,
                                    String roomId,
                                    String sender,
                                    String senderLocalpart,
                                    String body,
                                    long sentAt) {

    /**
     * @return le même message exprimé dans le modèle propre au BFF
     */
    public ChatMessageView toDomain() {
        return new ChatMessageView(eventId, roomId, senderLocalpart, body, Instant.ofEpochMilli(sentAt));
    }
}