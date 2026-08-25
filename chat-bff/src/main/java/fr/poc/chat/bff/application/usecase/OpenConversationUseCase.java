package fr.poc.chat.bff.application.usecase;

import fr.poc.chat.bff.application.service.UserRoomsService;
import fr.poc.chat.bff.domain.exception.ChatBackendUnavailableException;
import fr.poc.chat.bff.domain.exception.RoomNotFoundException;
import fr.poc.chat.bff.domain.model.ChatRoomView;
import fr.poc.chat.bff.domain.port.ChatBackendPort;

import java.util.List;

/**
 * Ouvre une nouvelle conversation, ou fait entrer quelqu'un dans une conversation existante.
 *
 * <p>Les deux opérations aboutissent dans Matrix, qui détient le salon et son appartenance ; le
 * BFF ne fait que porter l'intention.
 */
public class OpenConversationUseCase {

    private final ChatBackendPort backend;
    private final UserRoomsService userRooms;

    /**
     * @param backend   le backend de chat qui crée les salons et émet les invitations
     * @param userRooms vérifie que la conversation appartient à l'utilisateur avant d'y inviter
     */
    public OpenConversationUseCase(ChatBackendPort backend, UserRoomsService userRooms) {
        this.backend = backend;
        this.userRooms = userRooms;
    }

    /**
     * @param chatUser le créateur authentifié
     * @param name     le nom affiché de la conversation
     * @param invitees les noms d'utilisateurs à inviter, éventuellement aucun
     * @return la conversation créée
     * @throws IllegalArgumentException        si le nom est vide
     * @throws ChatBackendUnavailableException si la création échoue
     */
    public ChatRoomView create(String chatUser, String name, List<String> invitees) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("A conversation requires a name");
        }
        return backend.createRoom(chatUser, name.strip(), invitees == null ? List.of() : invitees);
    }

    /**
     * @param chatUser celui qui invite, authentifié
     * @param roomId   la conversation dans laquelle inviter
     * @param invitee  le nom d'utilisateur invité
     * @throws IllegalArgumentException        si aucun utilisateur n'est désigné
     * @throws RoomNotFoundException           si la conversation n'est pas l'une des siennes
     * @throws ChatBackendUnavailableException si l'invitation échoue
     */
    public void invite(String chatUser, String roomId, String invitee) {
        if (invitee == null || invitee.isBlank()) {
            throw new IllegalArgumentException("A user to invite is required");
        }
        userRooms.select(userRooms.roomsOf(chatUser), roomId);
        backend.invite(chatUser, roomId, invitee.strip());
    }
}