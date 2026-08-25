package fr.poc.chat.adapter.presentation.rest.dto;

import fr.poc.chat.adapter.domain.model.ChatMessage;

/**
 * Un message tel que le renvoie l'API REST, en clair.
 *
 * <p>L'auteur est exposé sous ses deux formes : les appelants affichent la partie locale et n'ont
 * jamais à analyser eux-mêmes un identifiant Matrix.
 *
 * @param eventId         l'identifiant attribué par le homeserver
 * @param roomId          la conversation à laquelle appartient le message
 * @param sender          l'identité Matrix pleinement qualifiée, par exemple {@code @alice:localhost}
 * @param senderLocalpart la même identité réduite à {@code alice}
 * @param body            le texte en clair
 * @param sentAt          la date, en millisecondes depuis l'epoch, à laquelle le homeserver l'a enregistré
 */
public record ChatMessageResponse(String eventId,
                                  String roomId,
                                  String sender,
                                  String senderLocalpart,
                                  String body,
                                  long sentAt) {

    /**
     * @param message le message du domaine à exposer
     * @return sa représentation de transport
     */
    public static ChatMessageResponse from(ChatMessage message) {
        return new ChatMessageResponse(
                message.eventId(),
                message.roomId().value(),
                message.sender().value(),
                message.sender().localpart(),
                message.body(),
                message.sentAt().toEpochMilli());
    }
}