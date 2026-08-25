package fr.poc.chat.bff.application.service;

import fr.poc.chat.bff.domain.exception.ChatBackendUnavailableException;
import fr.poc.chat.bff.domain.exception.RoomNotFoundException;
import fr.poc.chat.bff.domain.model.ChatRoomView;
import fr.poc.chat.bff.domain.port.ChatBackendPort;

import java.util.List;
import java.util.Optional;

/**
 * Service applicatif : indique quelles conversations possède un utilisateur, et laquelle il
 * regarde.
 *
 * <p>Rien n'est mis en cache ici. La liste des salons est un état Matrix : un salon créé par
 * quelqu'un d'autre, ou une invitation tout juste acceptée, doit apparaître au prochain chargement
 * de page, ce qu'une copie locale retarderait ou contredirait.
 *
 * <p>Partagé par les use cases d'espace de travail, d'envoi et d'invitation ; comme un use case ne
 * doit jamais en appeler un autre, cette recherche vit ici.
 */
public class UserRoomsService {

    private final ChatBackendPort backend;

    /**
     * @param backend le backend de chat qui détient les salons
     */
    public UserRoomsService(ChatBackendPort backend) {
        this.backend = backend;
    }

    /**
     * @param chatUser l'utilisateur authentifié
     * @return ses conversations, triées par nom
     * @throws ChatBackendUnavailableException si le backend est injoignable
     */
    public List<ChatRoomView> roomsOf(String chatUser) {
        return backend.rooms(chatUser);
    }

    /**
     * Choisit la conversation à afficher : celle demandée, ou la première disponible sinon.
     *
     * @param rooms  les conversations de l'utilisateur
     * @param roomId la conversation demandée, éventuellement {@code null}
     * @return la conversation à afficher, ou {@link Optional#empty()} si l'utilisateur n'en a
     *         encore aucune
     * @throws RoomNotFoundException si une conversation a été demandée sans faire partie des
     *                               siennes
     */
    public Optional<ChatRoomView> select(List<ChatRoomView> rooms, String roomId) {
        if (roomId == null || roomId.isBlank()) {
            return rooms.stream().findFirst();
        }
        return Optional.of(rooms.stream()
                .filter(room -> room.id().equals(roomId))
                .findFirst()
                .orElseThrow(() -> new RoomNotFoundException(roomId)));
    }
}