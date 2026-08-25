package fr.poc.chat.adapter.domain.port;

import fr.poc.chat.adapter.domain.model.MatrixSession;

import java.util.Optional;

/**
 * Port secondaire conservant les sessions Matrix ouvertes par l'adapter, afin qu'une seule
 * connexion serve de nombreux messages.
 */
public interface SessionStorePort {

    /**
     * @param localpart la partie locale Matrix de l'utilisateur du chat
     * @return la session détenue pour cet utilisateur, ou {@link Optional#empty()} s'il n'y en a pas
     */
    Optional<MatrixSession> findByLocalpart(String localpart);

    /**
     * Enregistre la session d'un utilisateur, en remplaçant celle qui existait éventuellement.
     *
     * @param localpart la partie locale Matrix de l'utilisateur du chat
     * @param session   la session fraîchement ouverte
     */
    void save(String localpart, MatrixSession session);

    /**
     * Oublie la session d'un utilisateur, typiquement parce que le homeserver a invalidé son
     * jeton ; le prochain appel qui en aura besoin se reconnectera.
     *
     * @param localpart la partie locale Matrix de l'utilisateur du chat
     */
    void evict(String localpart);
}