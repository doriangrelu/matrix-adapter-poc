package fr.poc.chat.adapter.domain.port;

import java.util.Optional;

/**
 * Port secondaire mémorisant jusqu'où chaque boucle de relais a drainé la timeline de son
 * utilisateur.
 *
 * <p>Conserver le curseur hors du processus est ce qui permet à un redémarrage de reprendre
 * exactement où il s'était arrêté, au lieu de rejouer tout l'historique ou de sauter en silence ce
 * qui s'est passé pendant l'arrêt de l'adapter.
 */
public interface SyncCursorStorePort {

    /**
     * @param localpart l'utilisateur du chat dont la timeline est drainée
     * @return le dernier curseur enregistré pour cet utilisateur, ou {@link Optional#empty()} au
     *         tout premier tour
     */
    Optional<String> findByLocalpart(String localpart);

    /**
     * Enregistre le curseur renvoyé par le dernier tour de synchronisation.
     *
     * @param localpart l'utilisateur du chat dont la timeline est drainée
     * @param nextBatch le curseur à partir duquel reprendre
     */
    void save(String localpart, String nextBatch);
}