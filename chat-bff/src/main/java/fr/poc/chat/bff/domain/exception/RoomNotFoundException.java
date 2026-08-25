package fr.poc.chat.bff.domain.exception;

/**
 * A user asked for a conversation that is not one of theirs.
 *
 * <p>Typically a stale link, or a room they have left: the page falls back to the room list rather
 * than failing outright.
 */
public class RoomNotFoundException extends RuntimeException {

    /**
     * @param roomId the conversation that was asked for
     */
    public RoomNotFoundException(String roomId) {
        super("No such conversation for this user: " + roomId);
    }
}
