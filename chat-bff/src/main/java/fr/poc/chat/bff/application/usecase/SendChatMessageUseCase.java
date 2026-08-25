package fr.poc.chat.bff.application.usecase;

import fr.poc.chat.bff.application.service.UserRoomsService;
import fr.poc.chat.bff.domain.exception.ChatBackendUnavailableException;
import fr.poc.chat.bff.domain.exception.RoomNotFoundException;
import fr.poc.chat.bff.domain.model.ChatMessageView;
import fr.poc.chat.bff.domain.port.ChatBackendPort;

/**
 * Transmet au backend de chat ce qu'un utilisateur authentifié a saisi, dans l'une de ses
 * conversations.
 *
 * <p>Rien n'est renvoyé en écho aux navigateurs depuis ici : le message revient par le flux
 * d'événements une fois que Matrix l'a stocké, ce qui garantit que ce qui s'affiche est bien ce
 * qui a été persisté.
 */
public class SendChatMessageUseCase {

    private final ChatBackendPort backend;
    private final UserRoomsService userRooms;

    /**
     * @param backend   le backend de chat sur lequel publier
     * @param userRooms vérifie que la conversation appartient bien à l'utilisateur
     */
    public SendChatMessageUseCase(ChatBackendPort backend, UserRoomsService userRooms) {
        this.backend = backend;
        this.userRooms = userRooms;
    }

    /**
     * @param chatUser l'auteur authentifié, pris dans la session et jamais dans le message reçu
     * @param roomId   la conversation dans laquelle publier
     * @param body     le texte saisi par l'utilisateur ; les espaces de bordure sont retirés
     * @return le message acquitté
     * @throws IllegalArgumentException        si le corps est vide
     * @throws RoomNotFoundException           si la conversation n'est pas l'une des siennes
     * @throws ChatBackendUnavailableException si le backend est injoignable
     */
    public ChatMessageView handle(String chatUser, String roomId, String body) {
        if (body == null || body.isBlank()) {
            throw new IllegalArgumentException("An empty message cannot be sent");
        }
        userRooms.select(userRooms.roomsOf(chatUser), roomId);
        return backend.send(chatUser, roomId, body.strip());
    }
}