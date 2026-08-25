package fr.poc.chat.bff.application.usecase;

import fr.poc.chat.bff.domain.model.ChatMessageView;
import fr.poc.chat.bff.domain.port.ChatPushPort;

/**
 * Remet aux navigateurs de son destinataire un message que le backend de chat vient de relayer.
 *
 * <p>C'est la moitié entrante de l'aller-retour : le message qui parvient à ce use case a déjà été
 * accepté, chiffré, stocké et relu par Matrix, dans la timeline de cet utilisateur précisément.
 */
public class DeliverIncomingMessageUseCase {

    private final ChatPushPort push;

    /**
     * @param push l'endroit par lequel les navigateurs connectés sont atteints
     */
    public DeliverIncomingMessageUseCase(ChatPushPort push) {
        this.push = push;
    }

    /**
     * @param recipient l'utilisateur auquel le message est destiné
     * @param message   le message à afficher
     */
    public void handle(String recipient, ChatMessageView message) {
        push.pushToUser(recipient, message);
    }
}