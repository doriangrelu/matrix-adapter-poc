package fr.poc.chat.adapter.presentation.rest.dto;

import fr.poc.chat.adapter.domain.model.ChatRoom;

/**
 * A conversation as returned by the REST API.
 *
 * @param roomId identifier assigned by the homeserver
 * @param name   display name of the room
 */
public record RoomResponse(String roomId, String name) {

    /**
     * @param room the domain room to expose
     * @return its wire representation
     */
    public static RoomResponse from(ChatRoom room) {
        return new RoomResponse(room.id().value(), room.name());
    }
}
