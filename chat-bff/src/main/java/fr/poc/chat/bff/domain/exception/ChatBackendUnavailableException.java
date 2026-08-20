package fr.poc.chat.bff.domain.exception;

/**
 * The chat backend could not be reached, or is not ready yet.
 *
 * <p>This is expected during the first seconds of a {@code docker compose up}, while Synapse is
 * still starting: the chat page catches it and stays usable rather than failing.
 */
public class ChatBackendUnavailableException extends RuntimeException {

    /**
     * @param message what could not be done
     */
    public ChatBackendUnavailableException(String message) {
        super(message);
    }

    /**
     * @param message what could not be done
     * @param cause   the underlying transport failure
     */
    public ChatBackendUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
