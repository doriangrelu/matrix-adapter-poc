package fr.poc.chat.adapter.infrastructure.messaging;

import fr.poc.chat.adapter.domain.model.ChatMessage;

/**
 * Wire format of the STOMP frames emitted by the adapter on {@code /topic/messages}.
 *
 * <p>It mirrors the REST representation on purpose: the BFF deserialises both with the same
 * record.
 *
 * @param eventId         identifier assigned by the homeserver
 * @param roomId          conversation the message belongs to
 * @param sender          fully qualified Matrix identity, e.g. {@code @alice:localhost}
 * @param senderLocalpart the same identity reduced to {@code alice}
 * @param body            the clear text
 * @param sentAt          epoch milliseconds at which the homeserver recorded it
 */
public record ChatMessagePayload(String eventId,
                                 String roomId,
                                 String sender,
                                 String senderLocalpart,
                                 String body,
                                 long sentAt) {

    /**
     * @param message the domain message to broadcast
     * @return its wire representation
     */
    public static ChatMessagePayload from(ChatMessage message) {
        return new ChatMessagePayload(
                message.eventId(),
                message.roomId().value(),
                message.sender().value(),
                message.sender().localpart(),
                message.body(),
                message.sentAt().toEpochMilli());
    }
}
