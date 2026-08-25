package fr.poc.chat.adapter.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Jusqu'où la boucle de relais d'un utilisateur a drainé sa timeline Matrix.
 */
@Entity
@Table(name = "sync_cursor")
public class SyncCursorEntity {

    @Id
    @Column(name = "localpart", nullable = false, length = 64)
    private String localpart;

    @Column(name = "next_batch", nullable = false, length = 512)
    private String nextBatch;

    /** Requis par JPA. */
    protected SyncCursorEntity() {
    }

    /**
     * @param localpart l'utilisateur du chat dont la timeline est drainée
     * @param nextBatch le curseur à partir duquel reprendre
     */
    public SyncCursorEntity(String localpart, String nextBatch) {
        this.localpart = localpart;
        this.nextBatch = nextBatch;
    }

    /**
     * @return la partie locale Matrix, clé primaire de la table
     */
    public String getLocalpart() {
        return localpart;
    }

    /**
     * @return le curseur à partir duquel reprendre
     */
    public String getNextBatch() {
        return nextBatch;
    }

    /**
     * @param nextBatch le curseur renvoyé par le dernier tour de synchronisation
     */
    public void setNextBatch(String nextBatch) {
        this.nextBatch = nextBatch;
    }
}