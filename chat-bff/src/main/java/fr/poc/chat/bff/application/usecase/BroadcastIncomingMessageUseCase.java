package fr.poc.chat.bff.application.usecase;

import fr.poc.chat.bff.domain.model.ChatMessageView;
import fr.poc.chat.bff.domain.port.ChatPushPort;

/**
 * Fans out to the browsers a message the chat backend just relayed.
 *
 * <p>This is the inbound half of the round trip: the message reaching this use case has already
 * been accepted, stored and read back by the homeserver.
 */
public class BroadcastIncomingMessageUseCase {

    private final ChatPushPort push;

    /**
     * @param push where connected browsers are reached
     */
    public BroadcastIncomingMessageUseCase(ChatPushPort push) {
        this.push = push;
    }

    /**
     * @param message the message to display to everyone
     */
    public void handle(ChatMessageView message) {
        push.broadcast(message);
    }
}
