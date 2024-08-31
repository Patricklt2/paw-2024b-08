package ar.edu.itba.paw.models.exceptions;

public class AnswerExistsException extends RuntimeException {
    public AnswerExistsException(String message, Throwable cause) {
        super(message, cause);
    }
}
