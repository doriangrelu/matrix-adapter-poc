package fr.poc.chat.adapter.domain.model;

/**
 * A message together with the chat user it is destined to.
 *
 * <p>The adapter drains one timeline per user, so an event is emitted once per recipient. The
 * recipient is therefore not a routing hint the consumer has to trust: it is whose Matrix sync the
 * message came out of, which means the homeserver already decided that this user may see it.
 *
 * @param recipientLocalpart the chat user in whose timeline the message appeared
 * @param message            the message itself, in clear text
 */
public record UserChatEvent(String recipientLocalpart, ChatMessage message) {

    /**
     * @throws IllegalArgumentException if the recipient or the message is missing
     */
    public UserChatEvent {
        if (recipientLocalpart == null || recipientLocalpart.isBlank()) {
            throw new IllegalArgumentException("An event requires a recipient");
        }
        if (message == null) {
            throw new IllegalArgumentException("An event requires a message");
        }
    }
}
