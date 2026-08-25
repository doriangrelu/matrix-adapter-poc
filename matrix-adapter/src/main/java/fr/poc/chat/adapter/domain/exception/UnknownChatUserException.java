package fr.poc.chat.adapter.domain.exception;

/**
 * Quelqu'un a demandé à l'adapter d'agir au nom d'un utilisateur qu'il n'a pas le droit
 * d'incarner.
 *
 * <p>C'est le garde-fou derrière l'en-tête {@code X-Chat-User} : détenir le jeton de service
 * permet d'atteindre l'adapter, pas de choisir une identité arbitraire.
 */
public class UnknownChatUserException extends ChatDomainException {

    /**
     * @param localpart l'identité qui a été refusée
     */
    public UnknownChatUserException(String localpart) {
        super("Unknown chat user: " + localpart);
    }
}