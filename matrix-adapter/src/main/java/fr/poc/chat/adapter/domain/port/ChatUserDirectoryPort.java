package fr.poc.chat.adapter.domain.port;

import fr.poc.chat.adapter.domain.model.ChatUserCredentials;

import java.util.List;
import java.util.Optional;

/**
 * Port secondaire exposant les utilisateurs du chat que l'adapter a le droit d'incarner.
 *
 * <p>Il fait aussi office de liste blanche : un appelant qui demande à agir au nom de quelqu'un
 * que l'annuaire ne connaît pas est refusé, ce qui empêche l'en-tête {@code X-Chat-User} d'être
 * une identité libre.
 */
public interface ChatUserDirectoryPort {

    /**
     * @param localpart la partie locale Matrix à rechercher
     * @return les identifiants permettant d'incarner cet utilisateur, ou {@link Optional#empty()}
     *         s'il est inconnu
     */
    Optional<ChatUserCredentials> findByLocalpart(String localpart);

    /**
     * Renvoie tous les utilisateurs connus ; utilisé au démarrage pour provisionner le homeserver.
     *
     * @return les identifiants de tous les utilisateurs connus, par ordre de partie locale
     */
    List<ChatUserCredentials> findAll();
}