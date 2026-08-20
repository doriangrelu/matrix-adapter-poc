package fr.poc.chat.adapter.domain.exception;

/**
 * The homeserver could not be reached, or refused an operation.
 *
 * <p>It is deliberately the single failure the Matrix port raises, so that no transport specific
 * exception ever leaks into the application layer. Callers generally retry: during a cold start it
 * simply means Synapse is not up yet.
 */
public class MatrixCommunicationException extends ChatDomainException {

    /**
     * @param message what could not be done
     */
    public MatrixCommunicationException(String message) {
        super(message);
    }

    /**
     * @param message what could not be done
     * @param cause   the underlying transport failure
     */
    public MatrixCommunicationException(String message, Throwable cause) {
        super(message, cause);
    }
}
