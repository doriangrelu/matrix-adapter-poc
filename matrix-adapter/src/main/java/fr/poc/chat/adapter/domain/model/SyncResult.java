package fr.poc.chat.adapter.domain.model;

import java.util.List;

/**
 * Résultat d'un tour de synchronisation long-polling contre le homeserver, pour un utilisateur.
 *
 * <p>Matrix diffuse sa timeline au moyen d'un curseur : chaque tour renvoie ce qui s'est passé
 * depuis le curseur précédent, plus le curseur à utiliser ensuite. Les événements portent encore
 * leur corps stocké, donc chiffré, et les invitations sont les salons auxquels l'utilisateur a été
 * convié sans les avoir encore rejoints.
 *
 * @param nextBatch   le curseur à passer à l'appel de synchronisation suivant
 * @param events      les événements de message reçus pendant ce tour, jamais {@code null}
 * @param invitations les salons auxquels l'utilisateur est actuellement invité, jamais {@code null}
 */
public record SyncResult(String nextBatch, List<RoomEvent> events, List<RoomId> invitations) {

    /**
     * Recopie défensivement les listes et remplace celles à {@code null} par des listes vides.
     */
    public SyncResult {
        events = events == null ? List.of() : List.copyOf(events);
        invitations = invitations == null ? List.of() : List.copyOf(invitations);
    }
}