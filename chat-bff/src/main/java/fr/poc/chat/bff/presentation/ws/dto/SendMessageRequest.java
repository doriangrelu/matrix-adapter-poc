package fr.poc.chat.bff.presentation.ws.dto;

/**
 * Trame envoyée par les navigateurs sur {@code /app/chat.send}.
 *
 * <p>Elle porte la conversation et le texte, jamais d'auteur : le BFF ne fait confiance qu'au
 * principal de la session STOMP.
 *
 * @param roomId la conversation dans laquelle publier
 * @param body   le texte saisi par l'utilisateur
 */
public record SendMessageRequest(String roomId, String body) {
}