package fr.poc.chat.adapter.domain.port;

import java.util.Optional;

/**
 * Driven port remembering how far each relay loop has drained its user's timeline.
 *
 * <p>Keeping the cursor outside of the process is what makes a restart resume exactly where it
 * stopped, instead of replaying the whole history or silently skipping what happened while the
 * adapter was down.
 */
public interface SyncCursorStorePort {

    /**
     * @param localpart the chat user whose timeline is being drained
     * @return the last cursor stored for that user, or {@link Optional#empty()} on a first run
     */
    Optional<String> findByLocalpart(String localpart);

    /**
     * Stores the cursor returned by the latest sync round.
     *
     * @param localpart the chat user whose timeline is being drained
     * @param nextBatch the cursor to resume from
     */
    void save(String localpart, String nextBatch);
}
