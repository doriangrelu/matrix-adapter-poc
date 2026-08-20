package fr.poc.chat.adapter.application.service;

import fr.poc.chat.adapter.domain.model.ChatMessage;
import fr.poc.chat.adapter.domain.model.RoomEvent;
import fr.poc.chat.adapter.domain.port.MessageCipherPort;

/**
 * Application service: turns clear text into what is stored on the homeserver, and back.
 *
 * <p>It is the single crossing point between the two representations of a message
 * ({@link ChatMessage} in clear, {@link RoomEvent} as stored), which is what makes it possible to
 * state that nothing reaches Synapse unencrypted.
 *
 * <p>Shared by the send, history and relay use cases, hence an application service rather than a
 * use case calling another one.
 */
public class MessageProtectionService {

    private final MessageCipherPort cipher;

    /**
     * @param cipher the server-side cipher to apply
     */
    public MessageProtectionService(MessageCipherPort cipher) {
        this.cipher = cipher;
    }

    /**
     * Prepares a body for the homeserver.
     *
     * @param clearText the text the user typed
     * @return the ciphertext to hand over to the Matrix gateway
     */
    public String protect(String clearText) {
        return cipher.encrypt(clearText);
    }

    /**
     * Reveals an event coming back from the homeserver.
     *
     * <p>Bodies that were not produced by this cipher are passed through untouched, so a room
     * containing older or foreign messages stays readable.
     *
     * @param event the event as stored on the homeserver
     * @return the same message with its body in clear text
     */
    public ChatMessage reveal(RoomEvent event) {
        String stored = event.storedBody();
        String body = cipher.isEncrypted(stored) ? cipher.decrypt(stored) : stored;
        return new ChatMessage(event.eventId(), event.roomId(), event.sender(), body, event.sentAt());
    }
}
