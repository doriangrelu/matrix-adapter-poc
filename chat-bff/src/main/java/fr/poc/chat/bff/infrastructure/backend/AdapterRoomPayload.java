package fr.poc.chat.bff.infrastructure.backend;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import fr.poc.chat.bff.domain.model.ChatRoomView;

/**
 * Wire format of a conversation as the adapter returns it.
 *
 * @param roomId identifier assigned by the chat backend
 * @param name   display name of the conversation
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record AdapterRoomPayload(String roomId, String name) {

    /**
     * @return the same conversation expressed in the BFF's own model
     */
    public ChatRoomView toDomain() {
        return new ChatRoomView(roomId, name);
    }
}
