package fr.poc.chat.bff.presentation.ws.dto;

/**
 * Frame sent by the browsers on {@code /app/chat.send}.
 *
 * <p>It carries the text and nothing else: any author found in an incoming frame would be ignored,
 * since the BFF trusts only the principal of the STOMP session.
 *
 * @param body the text typed by the user
 */
public record SendMessageRequest(String body) {
}
