package fr.poc.chat.adapter.application.usecase;

import fr.poc.chat.adapter.application.service.MatrixSessionService;
import fr.poc.chat.adapter.application.service.MessageProtectionService;
import fr.poc.chat.adapter.domain.exception.MatrixCommunicationException;
import fr.poc.chat.adapter.domain.model.MatrixSession;
import fr.poc.chat.adapter.domain.model.RoomEvent;
import fr.poc.chat.adapter.domain.model.RoomId;
import fr.poc.chat.adapter.domain.model.SyncResult;
import fr.poc.chat.adapter.domain.model.UserChatEvent;
import fr.poc.chat.adapter.domain.port.MatrixGatewayPort;
import fr.poc.chat.adapter.domain.port.SyncCursorStorePort;
import fr.poc.chat.adapter.domain.port.UserEventPublisherPort;

/**
 * Draine la timeline d'<em>un seul</em> utilisateur du chat et republie, déchiffré, ce qui y
 * apparaît.
 *
 * <p>Drainer par utilisateur plutôt qu'avec un compte de relais unique est ce qui rend le
 * multi-salons possible sans que l'adapter ait à raisonner sur qui a le droit de voir quoi : un
 * message apparaît dans la synchronisation d'un utilisateur précisément quand Matrix considère
 * qu'il y a droit.
 *
 * <p>Les invitations en attente sont acceptées au passage : c'est ainsi qu'un salon créé par
 * quelqu'un d'autre apparaît dans la liste d'un utilisateur.
 *
 * <p>Un appel effectue un seul tour de long-polling ; l'ordonnancement appartient à
 * l'infrastructure. Le curseur est persisté après chaque tour, de sorte qu'un redémarrage reprend
 * exactement où il s'était arrêté.
 */
public class RelayUserEventsUseCase {

    private final MatrixGatewayPort matrixGateway;
    private final MatrixSessionService sessions;
    private final MessageProtectionService protection;
    private final SyncCursorStorePort cursors;
    private final UserEventPublisherPort publisher;
    private final int syncTimeoutMillis;

    /**
     * @param matrixGateway     le homeserver à drainer
     * @param sessions          résout la session Matrix de l'utilisateur
     * @param protection        déchiffre les corps stockés
     * @param cursors           mémorise jusqu'où la timeline a été drainée
     * @param publisher         l'endroit où les messages sont émis
     * @param syncTimeoutMillis la durée pendant laquelle le homeserver peut garder la requête ouverte
     */
    public RelayUserEventsUseCase(MatrixGatewayPort matrixGateway,
                                  MatrixSessionService sessions,
                                  MessageProtectionService protection,
                                  SyncCursorStorePort cursors,
                                  UserEventPublisherPort publisher,
                                  int syncTimeoutMillis) {
        this.matrixGateway = matrixGateway;
        this.sessions = sessions;
        this.protection = protection;
        this.cursors = cursors;
        this.publisher = publisher;
        this.syncTimeoutMillis = syncTimeoutMillis;
    }

    /**
     * Effectue un tour de long-polling pour un utilisateur : accepte les invitations en attente,
     * puis publie les messages apparus.
     *
     * <p>Le tout premier tour d'un utilisateur ne fait que positionner le curseur. Matrix répond à
     * une synchronisation sans curseur par l'état courant complet, qui serait sinon rejoué comme
     * s'il s'agissait de trafic en direct.
     *
     * @param localpart l'utilisateur du chat dont la timeline est drainée
     * @throws MatrixCommunicationException si le tour échoue ; l'appelant est censé réessayer, le
     *                                      curseur enregistré restant intact
     */
    public void pumpOnce(String localpart) {
        MatrixSession session = sessions.sessionOf(localpart);
        String cursor = cursors.findByLocalpart(localpart).orElse(null);
        boolean priming = cursor == null;

        SyncResult result = matrixGateway.sync(session, cursor, syncTimeoutMillis);

        for (RoomId invitation : result.invitations()) {
            matrixGateway.join(session, invitation);
        }

        if (!priming) {
            for (RoomEvent event : result.events()) {
                publisher.publish(new UserChatEvent(localpart, protection.reveal(event)));
            }
        }
        cursors.save(localpart, result.nextBatch());
    }
}