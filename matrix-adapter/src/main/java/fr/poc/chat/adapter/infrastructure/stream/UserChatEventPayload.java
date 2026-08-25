package fr.poc.chat.adapter.infrastructure.stream;

import fr.poc.chat.adapter.domain.model.UserChatEvent;

/**
 * Wire format of the Server-Sent Events emitted by the adapter.
 *
 * @param recipient       the chat user in whose timeline the message appeared
 * @param eventId         identifier assigned by the homeserver
 * @param roomId          the conversation the message belongs to
 * @param sender          fully qualified Matrix identity of the author
 * @param senderLocalpart the same identity reduced to its localpart
 * @param body            the clear text
 * @param sentAt          epoch milliseconds at which the homeserver recorded it
 */
public record UserChatEventPayload(String recipient,
                                   String eventId,
                                   String roomId,
                                   String sender,
                                   String senderLocalpart,
                                   String body,
                                   long sentAt) {

    /**
     * @param event the relayed event
     * @return its wire representation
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
