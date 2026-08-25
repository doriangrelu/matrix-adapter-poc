package fr.poc.chat.adapter.domain.model;

/**
 * A conversation, as Matrix describes it.
 *
 * <p>Rooms are not managed by the adapter: they are created, named and joined on the homeserver,
 * and this record is only the projection of what Matrix answers. Nothing about them is cached.
 *
 * @param id   identifier assigned by the homeserver
 * @param name display name of the room, or the id when the room has no name
 */
public record ChatRoom(RoomId id, String name) {

    /**
     * @throws IllegalArgumentException if the identifier is missing
     */
    public ChatRoom {
        if (id == null) {
            throw new IllegalArgumentException("A room requires an id");
        }
        name = (name == null || name.isBlank()) ? id.value() : name;
    }
}
