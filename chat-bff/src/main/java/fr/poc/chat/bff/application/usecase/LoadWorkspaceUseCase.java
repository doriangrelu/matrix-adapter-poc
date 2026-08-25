package fr.poc.chat.bff.application.usecase;

import fr.poc.chat.bff.application.service.UserRoomsService;
import fr.poc.chat.bff.domain.exception.ChatBackendUnavailableException;
import fr.poc.chat.bff.domain.model.ChatMessageView;
import fr.poc.chat.bff.domain.model.ChatRoomView;
import fr.poc.chat.bff.domain.port.ChatBackendPort;

import java.util.List;
import java.util.Optional;

/**
 * Charge tout ce qu'il faut afficher lorsqu'un utilisateur ouvre le chat : ses conversations,
 * celle qu'il regarde, et son historique.
 *
 * <p>Tout rassembler en un seul appel est précisément la raison d'être d'un BFF : la page est
 * servie complète, et le navigateur n'ouvre sa connexion STOMP qu'ensuite, pour recevoir la suite.
 */
public class LoadWorkspaceUseCase {

    private final ChatBackendPort backend;
    private final UserRoomsService userRooms;
    private final int historySize;

    /**
     * @param backend     le backend de chat à interroger
     * @param userRooms   résout les conversations de l'utilisateur
     * @param historySize le nombre de messages passés à afficher
     */
    public LoadWorkspaceUseCase(ChatBackendPort backend, UserRoomsService userRooms, int historySize) {
        this.backend = backend;
        this.userRooms = userRooms;
        this.historySize = historySize;
    }

    /**
     * @param chatUser      l'utilisateur authentifié qui ouvre la page
     * @param requestedRoom la conversation demandée, {@code null} pour prendre la première
     * @return l'état de la page
     * @throws ChatBackendUnavailableException si le backend n'est pas encore prêt
     */
    public Workspace handle(String chatUser, String requestedRoom) {
        List<ChatRoomView> rooms = userRooms.roomsOf(chatUser);
        Optional<ChatRoomView> selected = userRooms.select(rooms, requestedRoom);
        List<ChatMessageView> messages = selected
                .map(room -> backend.history(chatUser, room.id(), historySize))
                .orElseGet(List::of);
        return new Workspace(rooms, selected.orElse(null), messages);
    }

    /**
     * L'état de la page de chat au moment du chargement.
     *
     * @param rooms    toutes les conversations de l'utilisateur, triées par nom
     * @param selected la conversation affichée, {@code null} quand l'utilisateur n'en a encore aucune
     * @param messages l'historique de la conversation affichée, du plus ancien au plus récent
     */
    public record Workspace(List<ChatRoomView> rooms, ChatRoomView selected, List<ChatMessageView> messages) {
    }
}