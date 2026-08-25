package fr.poc.chat.adapter.domain.exception;

/**
 * Un utilisateur a visé un salon qu'il n'a pas rejoint.
 *
 * <p>L'appartenance est décidée par Matrix ; cette exception ne fait que donner un nom à ce refus,
 * pour que la couche de présentation réponde {@code 403} au lieu de relayer une erreur du
 * homeserver.
 */
public class RoomNotAccessibleException extends ChatDomainException {

    /**
     * @param localpart l'utilisateur qui a été refusé
     * @param roomId    le salon qu'il visait
     */
    public RoomNotAccessibleException(String localpart, String roomId) {
        super("User " + localpart + " is not a member of room " + roomId);
    }
}