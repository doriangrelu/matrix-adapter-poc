package fr.poc.chat.bff.presentation.ws.dto;

/**
 * Frame sent by the browsers on {@code /app/chat.send}.
 *
 * <p>It carries the conversation and the text, never an author: the BFF trusts only the principal
 * of the STOMP session.
 *
 * @param roomId the conversation to publish in
 * @param body   the text typed by the user
 */
public record SendMessageRequest(String roomId, String body) {
}
