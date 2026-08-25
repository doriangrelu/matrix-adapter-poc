package fr.poc.chat.bff.presentation.ws.dto;

import fr.poc.chat.bff.domain.model.ChatMessageView;

/**
 * Trame poussée vers les navigateurs sur {@code /user/queue/messages}.
 *
 * <p>Elle nomme sa conversation : un navigateur reçoit sur cet unique abonnement tous les salons
 * auxquels il appartient, et affiche ou signale le message selon celui qui est ouvert.
 *
 * <p>L'horodatage voyage en millisecondes depuis l'epoch, afin que le navigateur le rende dans la
 * langue et le fuseau du lecteur.
 *
 * @param eventId l'identifiant du message, unique par message
 * @param roomId  la conversation à laquelle appartient le message
 * @param author  le nom d'utilisateur de l'auteur
 * @param body    le texte en clair
 * @param sentAt  la date, en millisecondes depuis l'epoch, à laquelle le backend l'a enregistré
 */
public record ChatMessagePayload(String eventId, String roomId, String author, String body, long sentAt) {

    /**
     * @param message le message à pousser
     * @return sa représentation de transport
     */
    public static ChatMessagePayload from(ChatMessageView message) {
        return new ChatMessagePayload(message.eventId(), message.roomId(), message.author(),
                message.body(), message.sentAt().toEpochMilli());
    }
}