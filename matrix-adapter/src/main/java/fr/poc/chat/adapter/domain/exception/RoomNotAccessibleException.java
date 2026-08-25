package fr.poc.chat.adapter.domain.exception;

/**
 * A user aimed at a room they have not joined.
 *
 * <p>Membership is decided by Matrix; this exception only gives that refusal a name, so that the
 * presentation layer can answer {@code 403} instead of relaying a homeserver error.
 */
public class RoomNotAccessibleException extends ChatDomainException {

    /**
     * @param localpart the user who was refused
     * @param roomId    the room they aimed at
     */
    public RoomNotAccessibleException(String localpart, String roomId) {
        super("User " + localpart + " is not a member of room " + roomId);
    }
}
