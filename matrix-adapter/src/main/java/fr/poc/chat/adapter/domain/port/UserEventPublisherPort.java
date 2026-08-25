package fr.poc.chat.adapter.domain.port;

import fr.poc.chat.adapter.domain.model.UserChatEvent;

/**
 * Port secondaire diffusant aux abonnés de l'adapter les messages relus depuis le homeserver.
 *
 * <p>La publication n'a lieu qu'une fois que Matrix a accepté, stocké et restitué l'événement : ce
 * que reçoivent les abonnés n'est donc jamais optimiste.
 */
public interface UserEventPublisherPort {

    /**
     * Émet un événement vers les consommateurs du flux de l'adapter.
     *
     * @param event le message et l'utilisateur auquel il est destiné
     */
    void publish(UserChatEvent event);
}