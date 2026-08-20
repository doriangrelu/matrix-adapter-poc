package fr.poc.chat.bff.infrastructure.backend;

import fr.poc.chat.bff.domain.model.ChatMessageView;

import java.time.Instant;

/**
 * Wire format shared by the REST responses and the STOMP frames of the adapter.
 *
 * <p>It is the anti-corruption boundary of the BFF: the Matrix flavoured fields stop here, and
 * {@link #toDomain()} keeps only what the front-end needs.
 *
 * @param eventId         identifier assigned by the chat backend
 * @param roomId          conversation the message belongs to
 * @param sender          fully qualified Matrix identity, ignored by the BFF
 * @param senderLocalpart the user name of the author
 * @param body            the clear text
 * @param sentAt          epoch milliseconds at which the backend recorded it
 */
public record AdapterMessagePayload(String eventId,
                                    String roomId,
                                    String sender,
                                    String senderLocalpart,
                                    String body,
                                    long sentAt) {

    /**
     * @return the same message expressed in the BFF's own model
     */
    public ChatMessageView toDomain() {
        return new ChatMessageView(eventId, senderLocalpart, body, Instant.ofEpochMilli(sentAt));
    }
}
