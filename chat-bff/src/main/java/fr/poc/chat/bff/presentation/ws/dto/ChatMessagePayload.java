package fr.poc.chat.bff.presentation.ws.dto;

import fr.poc.chat.bff.domain.model.ChatMessageView;

/**
 * Frame pushed to the browsers on {@code /user/queue/messages}.
 *
 * <p>It names its conversation: a browser receives every room it belongs to on that single
 * subscription, and displays or badges the message depending on which one is open.
 *
 * <p>The timestamp travels as epoch milliseconds so that the browser renders it in the reader's own
 * locale and time zone.
 *
 * @param eventId identifier of the message, unique per message
 * @param roomId  the conversation the message belongs to
 * @param author  user name of the author
 * @param body    the clear text
 * @param sentAt  epoch milliseconds at which the backend recorded it
 */
public record ChatMessagePayload(String eventId, String roomId, String author, String body, long sentAt) {

    /**
     * @param message the message to push
     * @return its wire representation
     */
    public static ChatMessagePayload from(ChatMessageView message) {
        return new ChatMessagePayload(message.eventId(), message.roomId(), message.author(),
                message.body(), message.sentAt().toEpochMilli());
    }
}
