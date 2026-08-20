package fr.poc.chat.adapter.domain.exception;

/**
 * Base class of the errors the domain is able to describe by itself.
 *
 * <p>Having a common ancestor lets the presentation layer decide, in one place, how domain
 * failures become HTTP responses, without the use cases ever knowing about HTTP.
 */
public abstract class ChatDomainException extends RuntimeException {

    /**
     * @param message what the domain refused, in business terms
     */
    protected ChatDomainException(String message) {
        super(message);
    }

    /**
     * @param message what the domain refused, in business terms
     * @param cause   the underlying technical failure, if any
     */
    protected ChatDomainException(String message, Throwable cause) {
        super(message, cause);
    }
}
