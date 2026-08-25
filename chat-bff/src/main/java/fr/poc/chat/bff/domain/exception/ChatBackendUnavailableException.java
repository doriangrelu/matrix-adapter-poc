package fr.poc.chat.bff.domain.exception;

/**
 * Le backend de chat n'a pas pu être joint, ou n'est pas encore prêt.
 *
 * <p>C'est attendu pendant les premières secondes d'un {@code docker compose up}, tant que Synapse
 * démarre : la page de chat l'intercepte et reste utilisable au lieu d'échouer.
 */
public class ChatBackendUnavailableException extends RuntimeException {

    /**
     * @param message ce qui n'a pas pu être fait
     */
    public ChatBackendUnavailableException(String message) {
        super(message);
    }

    /**
     * @param message ce qui n'a pas pu être fait
     * @param cause   l'échec de transport sous-jacent
     */
    public ChatBackendUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}