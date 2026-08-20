package fr.poc.chat.adapter.domain.model;

import java.util.List;

/**
 * Outcome of one long-polling sync round against the homeserver.
 *
 * <p>Matrix streams its timeline through a cursor: each round returns the events that happened
 * since the previous cursor, plus the cursor to use next. Losing the cursor means replaying the
 * conversation from the beginning, which is why the relay use case keeps it.
 *
 * @param nextBatch the cursor to hand over to the next sync call
 * @param events    the room message events received during this round, never {@code null}
 */
public record SyncResult(String nextBatch, List<RoomEvent> events) {

    /**
     * Defensively copies the events, and turns a {@code null} list into an empty one.
     */
    public SyncResult {
        events = events == null ? List.of() : List.copyOf(events);
    }
}
