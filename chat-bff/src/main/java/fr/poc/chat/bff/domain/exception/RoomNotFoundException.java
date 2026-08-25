package fr.poc.chat.bff.domain.exception;

/**
 * Un utilisateur a demandé une conversation qui n'est pas l'une des siennes.
 *
 * <p>Typiquement un lien périmé, ou un salon qu'il a quitté : la page retombe sur la liste des
 * salons plutôt que d'échouer.
 */
public class RoomNotFoundException extends RuntimeException {

    /**
     * @param roomId la conversation demandée
     */
    public RoomNotFoundException(String roomId) {
        super("No such conversation for this user: " + roomId);
    }
}