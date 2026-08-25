package fr.poc.chat.adapter.application.usecase;

import fr.poc.chat.adapter.application.service.MatrixSessionService;
import fr.poc.chat.adapter.application.service.MessageProtectionService;
import fr.poc.chat.adapter.application.service.RoomMembershipService;
import fr.poc.chat.adapter.domain.exception.MatrixCommunicationException;
import fr.poc.chat.adapter.domain.exception.RoomNotAccessibleException;
import fr.poc.chat.adapter.domain.exception.UnknownChatUserException;
import fr.poc.chat.adapter.domain.model.ChatMessage;
import fr.poc.chat.adapter.domain.model.MatrixSession;
import fr.poc.chat.adapter.domain.model.RoomId;
import fr.poc.chat.adapter.domain.port.MatrixGatewayPort;

import java.time.Instant;

/**
 * Publie un message au nom d'un utilisateur du chat, dans l'un des salons qu'il a rejoints,
 * chiffré avant d'atteindre le homeserver.
 *
 * <p>Le message est envoyé avec la session Matrix propre à l'auteur : le homeserver enregistre
 * donc le véritable auteur et applique les règles du salon.
 */
public class SendMessageUseCase {

    private final MatrixGatewayPort matrixGateway;
    private final MatrixSessionService sessions;
    private final RoomMembershipService memberships;
    private final MessageProtectionService protection;

    /**
     * @param matrixGateway le homeserver sur lequel publier
     * @param sessions      résout la session Matrix de l'auteur
     * @param memberships   vérifie que l'auteur est bien dans le salon
     * @param protection    chiffre le corps sur le chemin de la sortie
     */
    public SendMessageUseCase(MatrixGatewayPort matrixGateway,
                              MatrixSessionService sessions,
                              RoomMembershipService memberships,
                              MessageProtectionService protection) {
        this.matrixGateway = matrixGateway;
        this.sessions = sessions;
        this.memberships = memberships;
        this.protection = protection;
    }

    /**
     * Chiffre le corps, puis le confie à Matrix.
     *
     * <p>Le message renvoyé est un accusé de réception, pas ce que les abonnés afficheront : le
     * même message parvient à chaque membre par sa propre timeline, une fois que le homeserver l'a
     * stocké.
     *
     * @param command le message à publier
     * @return le message publié, en clair, portant l'identifiant d'événement attribué par Matrix
     * @throws UnknownChatUserException     si l'auteur n'est pas un utilisateur autorisé
     * @throws RoomNotAccessibleException   si l'auteur n'a pas rejoint ce salon
     * @throws MatrixCommunicationException si le homeserver refuse le message
     */
    public ChatMessage handle(SendMessageCommand command) {
        MatrixSession session = sessions.sessionOf(command.authorLocalpart());
        RoomId room = new RoomId(command.roomId());
        memberships.requireMembership(session, room);
        String eventId = matrixGateway.sendMessage(session, room, protection.protect(command.body()));
        return new ChatMessage(eventId, room, session.userId(), command.body(), Instant.now());
    }
}