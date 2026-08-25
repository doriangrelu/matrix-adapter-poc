package fr.poc.chat.adapter.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * How far the relay loop of one user has drained their Matrix timeline.
 */
@Entity
@Table(name = "sync_cursor")
public class SyncCursorEntity {

    @Id
    @Column(name = "localpart", nullable = false, length = 64)
    private String localpart;

    @Column(name = "next_batch", nullable = false, length = 512)
    private String nextBatch;

    /** Required by JPA. */
    protected SyncCursorEntity() {
    }

    /**
     * @param localpart the chat user whose timeline is drained
     * @param nextBatch the cursor to resume from
     */
    public SyncCursorEntity(String localpart, String nextBatch) {
        this.localpart = localpart;
        this.nextBatch = nextBatch;
    }

    /**
     * @return the Matrix localpart, primary key of the table
     */
    public String getLocalpart() {
        return localpart;
    }

    /**
     * @return the cursor to resume from
     */
    public String getNextBatch() {
        return nextBatch;
    }

    /**
     * @param nextBatch the cursor returned by the latest sync round
     */
    public void setNextBatch(String nextBatch) {
        this.nextBatch = nextBatch;
    }
}
