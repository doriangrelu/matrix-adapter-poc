package fr.poc.chat.adapter.presentation.rest.dto;

import fr.poc.chat.adapter.domain.model.ChatMessage;

/**
 * A message as returned by the REST API, in clear text.
 *
 * <p>Both the fully qualified sender and its localpart are exposed: callers display the latter and
 * never have to parse a Matrix identifier themselves.
 *
 * @param eventId         identifier assigned by the homeserver
 * @param roomId          conversation the message belongs to
 * @param sender          fully qualified Matrix identity, e.g. {@code @alice:localhost}
 * @param senderLocalpart the same identity reduced to {@code alice}
 * @param body            the clear text
 * @param sentAt          epoch milliseconds at which the homeserver recorded it
 */
public record ChatMessageResponse(String eventId,
                                  String roomId,
                                  String sender,
                                  String senderLocalpart,
                                  String body,
                                  long sentAt) {

    /**
     * @param message the domain message to expose
     * @return its wire representation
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
