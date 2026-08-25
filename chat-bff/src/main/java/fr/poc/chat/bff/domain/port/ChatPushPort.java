package fr.poc.chat.bff.domain.port;

import fr.poc.chat.bff.domain.model.ChatMessageView;

/**
 * Port secondaire : pousse un message vers les navigateurs d'un utilisateur.
 *
 * <p>S'adresser à un utilisateur plutôt qu'à un salon est ce qui garde le multi-salons simple. Le
 * backend a déjà décidé qui avait droit à un message : il n'y a donc aucune diffusion par salon à
 * calculer ici, et un navigateur n'a besoin que d'un seul abonnement quel que soit son nombre de
 * conversations.
 */
public interface ChatPushPort {

    /**
     * @param recipient le nom d'utilisateur auquel remettre le message
     * @param message   le message confirmé par le backend
     */
    void pushToUser(String recipient, ChatMessageView message);
}