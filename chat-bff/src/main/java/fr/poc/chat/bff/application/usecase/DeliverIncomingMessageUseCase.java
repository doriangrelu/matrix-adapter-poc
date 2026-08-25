package fr.poc.chat.bff.application.usecase;

import fr.poc.chat.bff.domain.model.ChatMessageView;
import fr.poc.chat.bff.domain.port.ChatPushPort;

/**
 * Hands a message the chat backend just relayed to the browsers of its recipient.
 *
 * <p>This is the inbound half of the round trip: the message reaching this use case has already
 * been accepted, encrypted, stored and read back by Matrix, in the timeline of that very user.
 */
public class DeliverIncomingMessageUseCase {

    private final ChatPushPort push;

    /**
     * @param push where connected browsers are reached
     */
    public DeliverIncomingMessageUseCase(ChatPushPort push) {
        this.push = push;
    }

    /**
     * @param recipient the user the message is destined to
     * @param message   the message to display
     */
    public void handle(String recipient, ChatMessageView message) {
        push.pushToUser(recipient, message);
    }
}
