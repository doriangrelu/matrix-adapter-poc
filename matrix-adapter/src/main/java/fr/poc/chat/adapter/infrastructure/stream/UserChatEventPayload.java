package fr.poc.chat.adapter.infrastructure.stream;

import fr.poc.chat.adapter.domain.model.UserChatEvent;

/**
 * Format de transport des événements Server-Sent Events émis par l'adapter.
 *
 * @param recipient       l'utilisateur du chat dans la timeline duquel le message est apparu
 * @param eventId         l'identifiant attribué par le homeserver
 * @param roomId          la conversation à laquelle appartient le message
 * @param sender          l'identité Matrix pleinement qualifiée de l'auteur
 * @param senderLocalpart la même identité réduite à sa partie locale
 * @param body            le texte en clair
 * @param sentAt          la date, en millisecondes depuis l'epoch, à laquelle le homeserver l'a enregistré
 */
public record UserChatEventPayload(String recipient,
                                   String eventId,
                                   String roomId,
                                   String sender,
                                   String senderLocalpart,
                                   String body,
                                   long sentAt) {

    /**
     * @param event l'événement relayé
     * @return sa représentation de transport
     */
    public static UserChatEventPayload from(UserChatEvent event) {
        return new UserChatEventPayload(
                event.recipientLocalpart(),
                event.message().eventId(),
                event.message().roomId().value(),
                event.message().sender().value(),
                event.message().sender().localpart(),
                event.message().body(),
                event.message().sentAt().toEpochMilli());
    }
}