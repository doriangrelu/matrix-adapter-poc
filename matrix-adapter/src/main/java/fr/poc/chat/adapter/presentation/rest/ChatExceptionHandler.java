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
 * Translates domain failures into HTTP semantics, keeping that concern out of the use cases.
 */
@RestControllerAdvice
public class ChatExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(ChatExceptionHandler.class);

    /**
     * A caller asked to act as somebody the adapter does not impersonate: {@code 403}.
     *
     * @param exception the rejected identity
     * @return the problem detail sent back
     */
    @ExceptionHandler(UnknownChatUserException.class)
    public ProblemDetail onUnknownUser(UnknownChatUserException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, exception.getMessage());
    }

    /**
     * A user aimed at a room they have not joined: {@code 403}. Matrix would refuse it too, but
     * saying so here keeps the answer explicit.
     *
     * @param exception the refused access
     * @return the problem detail sent back
     */
    @ExceptionHandler(RoomNotAccessibleException.class)
    public ProblemDetail onRoomNotAccessible(RoomNotAccessibleException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, exception.getMessage());
    }

    /**
     * The homeserver failed or is not ready: {@code 502}, since the fault is downstream and the
     * caller may retry.
     *
     * @param exception the underlying failure
     * @return the problem detail sent back
     */
    @ExceptionHandler(MatrixCommunicationException.class)
    public ProblemDetail onMatrixFailure(MatrixCommunicationException exception) {
        LOGGER.error("Homeserver communication failure", exception);
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY, exception.getMessage());
    }

    /**
     * A domain invariant rejected the input, typically an empty body: {@code 400}.
     *
     * @param exception the violated invariant
     * @return the problem detail sent back
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail onInvalidInput(IllegalArgumentException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
    }
}
