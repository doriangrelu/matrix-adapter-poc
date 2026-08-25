package fr.poc.chat.bff.infrastructure.backend;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import fr.poc.chat.bff.domain.model.ChatRoomView;

/**
 * Format de transport d'une conversation telle que la renvoie l'adapter.
 *
 * @param roomId l'identifiant attribué par le backend de chat
 * @param name   le nom affiché de la conversation
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record AdapterRoomPayload(String roomId, String name) {

    /**
     * @return la même conversation exprimée dans le modèle propre au BFF
     */
    public ChatRoomView toDomain() {
        return new ChatRoomView(roomId, name);
    }
}