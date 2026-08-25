package fr.poc.chat.adapter.presentation.rest.dto;

import fr.poc.chat.adapter.domain.model.ChatRoom;

/**
 * Une conversation telle que la renvoie l'API REST.
 *
 * @param roomId l'identifiant attribué par le homeserver
 * @param name   le nom affiché du salon
 */
public record RoomResponse(String roomId, String name) {

    /**
     * @param room le salon du domaine à exposer
     * @return sa représentation de transport
     */
    public static RoomResponse from(ChatRoom room) {
        return new RoomResponse(room.id().value(), room.name());
    }
}