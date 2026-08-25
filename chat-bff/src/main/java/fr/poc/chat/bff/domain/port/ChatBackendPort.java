package fr.poc.chat.bff.domain.port;

import fr.poc.chat.bff.domain.exception.ChatBackendUnavailableException;
import fr.poc.chat.bff.domain.model.ChatMessageView;
import fr.poc.chat.bff.domain.model.ChatRoomView;

import java.util.List;

/**
 * Port secondaire : les capacités de chat que le BFF délègue au micro-service adapter.
 *
 * <p>Rien dans cette interface ne mentionne Matrix, HTTP ni le chiffrement. Remplacer l'adapter
 * par un autre backend de chat revient à écrire une autre implémentation.
 */
public interface ChatBackendPort {

    /**
     * @param chatUser l'utilisateur authentifié pour lequel l'appel est fait
     * @return les conversations qu'il a rejointes, triées par nom
     * @throws ChatBackendUnavailableException si le backend est injoignable
     */
    List<ChatRoomView> rooms(String chatUser);

    /**
     * Crée une conversation et y invite ses premiers membres.
     *
     * @param chatUser le créateur authentifié
     * @param name     le nom affiché de la conversation
     * @param invitees les noms d'utilisateurs à inviter, éventuellement aucun
     * @return la conversation créée
     * @throws ChatBackendUnavailableException si la création échoue
     */
    ChatRoomView createRoom(String chatUser, String name, List<String> invitees);

    /**
     * Invite un utilisateur dans une conversation existante.
     *
     * @param chatUser celui qui invite, authentifié
     * @param roomId   la conversation dans laquelle inviter
     * @param invitee  le nom d'utilisateur invité
     * @throws ChatBackendUnavailableException si l'invitation échoue
     */
    void invite(String chatUser, String roomId, String invitee);

    /**
     * Charge les derniers messages d'une conversation.
     *
     * @param chatUser l'utilisateur authentifié pour lequel l'appel est fait
     * @param roomId   la conversation à lire
     * @param limit    le nombre maximum de messages à renvoyer
     * @return les messages en clair, du plus ancien au plus récent
     * @throws ChatBackendUnavailableException si l'historique ne peut pas être lu
     */
    List<ChatMessageView> history(String chatUser, String roomId, int limit);

    /**
     * Publie un message écrit par l'utilisateur indiqué.
     *
     * @param chatUser l'auteur authentifié
     * @param roomId   la conversation dans laquelle publier
     * @param body     le texte en clair à publier
     * @return le message acquitté ; les navigateurs sont mis à jour par le flux d'événements, pas
     *         par cette valeur
     * @throws ChatBackendUnavailableException si le message ne peut pas être délivré
     */
    ChatMessageView send(String chatUser, String roomId, String body);
}