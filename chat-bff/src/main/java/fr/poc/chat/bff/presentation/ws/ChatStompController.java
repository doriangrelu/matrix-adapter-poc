package fr.poc.chat.bff.presentation.ws;

import fr.poc.chat.bff.application.usecase.SendChatMessageUseCase;
import fr.poc.chat.bff.presentation.ws.dto.SendMessageRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.handler.annotation.MessageExceptionHandler;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.stereotype.Controller;

import java.security.Principal;

/**
 * Adaptateur primaire pour les trames STOMP venant des navigateurs.
 *
 * <p>La trame nomme la conversation, jamais l'auteur : l'auteur est le principal que Spring
 * Security a attaché à la session, et savoir si cet utilisateur peut écrire dans cette
 * conversation est tranché plus loin, par Matrix.
 */
@Controller
public class ChatStompController {

    private static final Logger LOGGER = LoggerFactory.getLogger(ChatStompController.class);

    private final SendChatMessageUseCase sendChatMessage;

    /**
     * @param sendChatMessage transmet le message au backend de chat
     */
    public ChatStompController(SendChatMessageUseCase sendChatMessage) {
        this.sendChatMessage = sendChatMessage;
    }

    /**
     * Traite {@code /app/chat.send}.
     *
     * <p>Ne renvoie volontairement rien : le message parvient au navigateur de chaque membre,
     * expéditeur compris, par le flux d'événements, une fois que Matrix l'a stocké.
     *
     * @param request   la conversation et le texte saisi par l'utilisateur
     * @param principal l'auteur authentifié
     */
    @MessageMapping("/chat.send")
    public void send(@Payload SendMessageRequest request, Principal principal) {
        sendChatMessage.handle(principal.getName(), request.roomId(), request.body());
    }

    /**
     * Signale une trame refusée à son seul expéditeur, sur {@code /user/queue/errors}.
     *
     * @param exception ce qui s'est mal passé
     * @return le message montré à cet utilisateur
     */
    @MessageExceptionHandler
    @SendToUser("/queue/errors")
    public String onError(Exception exception) {
        LOGGER.warn("Rejected chat frame: {}", exception.getMessage());
        return exception.getMessage();
    }
}