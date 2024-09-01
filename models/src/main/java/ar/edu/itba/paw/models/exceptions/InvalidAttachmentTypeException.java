package ar.edu.itba.paw.models.exceptions;

public class InvalidAttachmentTypeException extends RuntimeException {
    public InvalidAttachmentTypeException(String message, Throwable cause) {
        super(message, cause);
    }
}
