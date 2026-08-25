package fr.poc.chat.adapter.domain.port;

import fr.poc.chat.adapter.domain.exception.MatrixCommunicationException;
import fr.poc.chat.adapter.domain.model.ChatRoom;
import fr.poc.chat.adapter.domain.model.MatrixSession;
import fr.poc.chat.adapter.domain.model.RoomEvent;
import fr.poc.chat.adapter.domain.model.RoomId;
import fr.poc.chat.adapter.domain.model.SyncResult;

import java.util.List;
import java.util.Optional;

/**
 * Port secondaire : tout ce dont l'adapter a besoin de la part d'un homeserver Matrix.
 *
 * <p>Les salons et l'appartenance sont l'affaire du homeserver, pas celle de l'adapter — ce port
 * interroge, il ne décide jamais. Les corps de messages, eux, le traversent déjà chiffrés : cette
 * interface ne sait rien de leur contenu.
 *
 * <p>Les échecs techniques sont signalés par une {@link MatrixCommunicationException}, afin que
 * les use cases ne voient jamais d'exception de transport.
 */
public interface MatrixGatewayPort {

    /**
     * Enregistre un utilisateur, sans rien faire si la partie locale est déjà prise.
     *
     * @param localpart la partie locale Matrix à créer
     * @param password  le mot de passe à définir
     * @throws MatrixCommunicationException si le homeserver refuse l'enregistrement pour une autre
     *                                      raison que l'existence préalable de l'utilisateur
     */
    void registerIfAbsent(String localpart, String password);

    /**
     * Ouvre une session pour un utilisateur.
     *
     * @param localpart la partie locale Matrix sous laquelle se connecter
     * @param password  le mot de passe correspondant
     * @return la session ouverte, ou {@link Optional#empty()} si les identifiants ont été refusés
     */
    Optional<MatrixSession> login(String localpart, String password);

    /**
     * Liste les salons que le détenteur de la session a rejoints, avec leur nom affiché.
     *
     * @param session la session à inspecter
     * @return les salons rejoints, triés par nom
     * @throws MatrixCommunicationException si le homeserver ne peut pas être interrogé
     */
    List<ChatRoom> listJoinedRooms(MatrixSession session);

    /**
     * Crée un salon privé et y invite les utilisateurs indiqués.
     *
     * @param session  la session qui crée le salon
     * @param name     le nom affiché du salon
     * @param invitees les identités Matrix pleinement qualifiées à inviter, éventuellement aucune
     * @return le salon créé
     * @throws MatrixCommunicationException si la création échoue
     */
    ChatRoom createRoom(MatrixSession session, String name, List<String> invitees);

    /**
     * Invite un utilisateur dans un salon dont le détenteur de la session est membre.
     *
     * @param session la session qui émet l'invitation
     * @param roomId  le salon dans lequel inviter
     * @param userId  l'identité Matrix pleinement qualifiée à inviter
     * @throws MatrixCommunicationException si le homeserver refuse l'invitation
     */
    void invite(MatrixSession session, RoomId roomId, String userId);

    /**
     * Fait entrer le détenteur de la session dans un salon ; rejoindre deux fois est sans effet.
     *
     * @param session la session qui rejoint le salon
     * @param roomId  le salon à rejoindre
     * @throws MatrixCommunicationException si le homeserver refuse l'entrée
     */
    void join(MatrixSession session, RoomId roomId);

    /**
     * Publie un message dans un salon.
     *
     * @param session       la session qui écrit le message
     * @param roomId        le salon visé
     * @param protectedBody le corps <em>déjà</em> chiffré par la couche applicative ; ce port ne
     *                      chiffre jamais rien lui-même
     * @return l'identifiant que le homeserver a attribué à l'événement créé
     * @throws MatrixCommunicationException si le message ne peut pas être délivré, en particulier
     *                                      lorsque l'utilisateur n'est pas membre du salon
     */
    String sendMessage(MatrixSession session, RoomId roomId, String protectedBody);

    /**
     * Renvoie les derniers messages d'un salon, du plus ancien au plus récent, avec leur corps
     * stocké, donc chiffré.
     *
     * @param session la session qui lit le salon
     * @param roomId  le salon à lire
     * @param limit   le nombre maximum d'événements à renvoyer
     * @return les événements, du plus ancien au plus récent, éventuellement aucun
     * @throws MatrixCommunicationException si l'historique ne peut pas être lu
     */
    List<RoomEvent> fetchHistory(MatrixSession session, RoomId roomId, int limit);

    /**
     * Interroge le homeserver en long-polling sur ce qui est nouveau dans <em>tous</em> les salons
     * du détenteur de la session. L'appel bloque jusqu'à ce qu'il se passe quelque chose ou que le
     * délai expire.
     *
     * @param session       la session dont la timeline est drainée
     * @param since         le curseur renvoyé par le tour précédent ; {@code null} signifie
     *                      « partir de maintenant », auquel cas les événements renvoyés doivent
     *                      être ignorés
     * @param timeoutMillis la durée pendant laquelle le homeserver peut garder la requête ouverte
     * @return le nouveau curseur, les événements et les invitations en attente
     * @throws MatrixCommunicationException si le tour échoue
     */
    SyncResult sync(MatrixSession session, String since, int timeoutMillis);
}