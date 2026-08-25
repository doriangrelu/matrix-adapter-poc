package fr.poc.chat.adapter.presentation.rest;

import fr.poc.chat.adapter.domain.exception.MatrixCommunicationException;
import fr.poc.chat.adapter.domain.exception.RoomNotAccessibleException;
import fr.poc.chat.adapter.domain.exception.UnknownChatUserException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Traduit les échecs du domaine en sémantique HTTP, ce qui garde cette préoccupation hors des use
 * cases.
 */
@RestControllerAdvice
public class ChatExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(ChatExceptionHandler.class);

    /**
     * Un appelant a demandé à agir au nom de quelqu'un que l'adapter n'incarne pas : {@code 403}.
     *
     * @param exception l'identité refusée
     * @return le détail de problème renvoyé
     */
    @ExceptionHandler(UnknownChatUserException.class)
    public ProblemDetail onUnknownUser(UnknownChatUserException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, exception.getMessage());
    }

    /**
     * Un utilisateur a visé un salon qu'il n'a pas rejoint : {@code 403}. Matrix le refuserait
     * aussi, mais le dire ici rend la réponse explicite.
     *
     * @param exception l'accès refusé
     * @return le détail de problème renvoyé
     */
    @ExceptionHandler(RoomNotAccessibleException.class)
    public ProblemDetail onRoomNotAccessible(RoomNotAccessibleException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, exception.getMessage());
    }

    /**
     * Le homeserver a échoué ou n'est pas prêt : {@code 502}, puisque la faute est en aval et que
     * l'appelant peut réessayer.
     *
     * @param exception l'échec sous-jacent
     * @return le détail de problème renvoyé
     */
    @ExceptionHandler(MatrixCommunicationException.class)
    public ProblemDetail onMatrixFailure(MatrixCommunicationException exception) {
        LOGGER.error("Homeserver communication failure", exception);
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY, exception.getMessage());
    }

    /**
     * Un invariant du domaine a rejeté l'entrée, typiquement un corps vide : {@code 400}.
     *
     * @param exception l'invariant violé
     * @return le détail de problème renvoyé
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail onInvalidInput(IllegalArgumentException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
    }
}