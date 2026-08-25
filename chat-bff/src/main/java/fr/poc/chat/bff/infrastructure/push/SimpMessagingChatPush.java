package fr.poc.chat.bff.infrastructure.push;

import fr.poc.chat.bff.domain.model.ChatMessageView;
import fr.poc.chat.bff.domain.port.ChatPushPort;
import fr.poc.chat.bff.presentation.ws.dto.ChatMessagePayload;
import org.springframework.messaging.simp.SimpMessagingTemplate;

/**
 * Pousse les messages vers les navigateurs d'un utilisateur, par le broker STOMP du BFF.
 *
 * <p>La remise passe par les destinations utilisateur de Spring : le message est écrit sur
 * {@code /user/queue/messages}, que Spring résout vers les seules sessions de cet utilisateur.
 * Aucun sujet par salon, et donc aucun abonnement par salon à autoriser — un navigateur s'abonne
 * une fois et reçoit toutes les conversations auxquelles il a droit.
 */
public class SimpMessagingChatPush implements ChatPushPort {

    /** Destination à laquelle s'abonnent les navigateurs, résolue par utilisateur par Spring. */
    public static final String USER_MESSAGES_QUEUE = "/queue/messages";

    private final SimpMessagingTemplate messagingTemplate;

    /**
     * @param messagingTemplate le broker STOMP qui sert les navigateurs
     */
    public SimpMessagingChatPush(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @Override
    public void pushToUser(String recipient, ChatMessageView message) {
        messagingTemplate.convertAndSendToUser(recipient, USER_MESSAGES_QUEUE,
                ChatMessagePayload.from(message));
    }
}