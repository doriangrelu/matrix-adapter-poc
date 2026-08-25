package fr.poc.chat.bff.domain.model;

/**
 * A conversation as the front-end needs it.
 *
 * <p>Rooms are not modelled by the BFF: this record is only what the chat backend answered, and it
 * is rebuilt on every request rather than kept anywhere.
 *
 * @param id   identifier assigned by the backend
 * @param name display name shown in the room list
 */
public record ChatRoomView(String id, String name) {

    /**
     * @throws IllegalArgumentException if the identifier is blank
     */
    public ChatRoomView {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("A room requires an id");
        }
        name = (name == null || name.isBlank()) ? id : name;
    }
}
