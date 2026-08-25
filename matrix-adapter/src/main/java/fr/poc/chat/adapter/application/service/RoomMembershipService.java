package fr.poc.chat.adapter.application.service;

import fr.poc.chat.adapter.domain.exception.RoomNotAccessibleException;
import fr.poc.chat.adapter.domain.model.ChatRoom;
import fr.poc.chat.adapter.domain.model.MatrixSession;
import fr.poc.chat.adapter.domain.model.RoomId;
import fr.poc.chat.adapter.domain.port.MatrixGatewayPort;

import java.util.List;

/**
 * Service applicatif : répond à « quels salons cet utilisateur possède-t-il, et a-t-il le droit de
 * toucher à celui-là ? ».
 *
 * <p>La réponse vient toujours de Matrix, jamais d'un cache local : l'appartenance est un état que
 * le homeserver détient, et le dupliquer ici reviendrait à entretenir une seconde vérité,
 * divergente.
 *
 * <p>Partagé par les use cases de listage, d'envoi, d'historique et d'invitation ; comme un use
 * case ne doit jamais en appeler un autre, cette recherche vit ici.
 */
public class RoomMembershipService {

    private final MatrixGatewayPort matrixGateway;

    /**
     * @param matrixGateway le homeserver qui détient l'état d'appartenance
     */
    public RoomMembershipService(MatrixGatewayPort matrixGateway) {
        this.matrixGateway = matrixGateway;
    }

    /**
     * @param session la session Matrix de l'utilisateur
     * @return les salons que cet utilisateur a rejoints
     */
    public List<ChatRoom> roomsOf(MatrixSession session) {
        return matrixGateway.listJoinedRooms(session);
    }

    /**
     * Vérifie qu'un utilisateur peut agir dans un salon, et renvoie ce salon.
     *
     * <p>Matrix refuserait l'opération de toute façon ; demander d'abord transforme un {@code 403}
     * brut du homeserver en un échec que les appelants savent décrire.
     *
     * @param session la session Matrix de l'utilisateur
     * @param roomId  le salon visé
     * @return le salon, tel que l'utilisateur le voit
     * @throws RoomNotAccessibleException si l'utilisateur n'a pas rejoint ce salon
     */
    public ChatRoom requireMembership(MatrixSession session, RoomId roomId) {
        return roomsOf(session).stream()
                .filter(room -> room.id().equals(roomId))
                .findFirst()
                .orElseThrow(() -> new RoomNotAccessibleException(session.userId().localpart(), roomId.value()));
    }
}