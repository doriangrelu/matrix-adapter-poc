package fr.poc.chat.adapter.domain.model;

import java.util.List;

/**
 * Outcome of one long-polling sync round against the homeserver, for one user.
 *
 * <p>Matrix streams its timeline through a cursor: each round returns what happened since the
 * previous cursor, plus the cursor to use next. The events still carry their stored (ciphered)
 * bodies, and the invitations are the rooms the user has been invited to but has not joined yet.
 *
 * @param nextBatch   the cursor to hand over to the next sync call
 * @param events      the message events received during this round, never {@code null}
 * @param invitations the rooms the user is currently invited to, never {@code null}
 */
public record SyncResult(String nextBatch, List<RoomEvent> events, List<RoomId> invitations) {

    /**
     * Defensively copies the lists, and turns {@code null} ones into empty ones.
     */
    public SyncResult {
        events = events == null ? List.of() : List.copyOf(events);
        invitations = invitations == null ? List.of() : List.copyOf(invitations);
    }
}
