package fr.poc.chat.adapter.domain.exception;

/**
 * Classe de base des erreurs que le domaine sait décrire par lui-même.
 *
 * <p>Un ancêtre commun permet à la couche de présentation de décider en un seul endroit comment
 * les échecs métier deviennent des réponses HTTP, sans que les use cases n'entendent jamais parler
 * de HTTP.
 */
public abstract class ChatDomainException extends RuntimeException {

    /**
     * @param message ce que le domaine a refusé, en termes métier
     */
    protected ChatDomainException(String message) {
        super(message);
    }

    /**
     * @param message ce que le domaine a refusé, en termes métier
     * @param cause   l'échec technique sous-jacent, le cas échéant
     */
    protected ChatDomainException(String message, Throwable cause) {
        super(message, cause);
    }
}