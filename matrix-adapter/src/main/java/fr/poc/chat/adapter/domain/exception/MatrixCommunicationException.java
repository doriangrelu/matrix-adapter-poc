package fr.poc.chat.adapter.domain.exception;

/**
 * Le homeserver n'a pas pu être joint, ou a refusé une opération.
 *
 * <p>C'est volontairement le seul échec que lève le port Matrix, afin qu'aucune exception propre à
 * un transport ne fuie vers la couche applicative. Les appelants réessaient en général : au
 * démarrage à froid, cela signifie simplement que Synapse n'est pas encore prêt.
 */
public class MatrixCommunicationException extends ChatDomainException {

    /**
     * @param message ce qui n'a pas pu être fait
     */
    public MatrixCommunicationException(String message) {
        super(message);
    }

    /**
     * @param message ce qui n'a pas pu être fait
     * @param cause   l'échec de transport sous-jacent
     */
    public MatrixCommunicationException(String message, Throwable cause) {
        super(message, cause);
    }
}