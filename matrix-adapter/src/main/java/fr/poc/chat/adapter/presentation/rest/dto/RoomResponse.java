package fr.poc.chat.adapter.presentation.rest.dto;

/**
 * Answer of {@code GET /api/v1/rooms/default}.
 *
 * @param roomId identifier of the conversation the POC is about
 */
public record RoomResponse(String roomId) {
}
