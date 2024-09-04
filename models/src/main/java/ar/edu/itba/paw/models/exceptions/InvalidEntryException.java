package ar.edu.itba.paw.models.exceptions;

public class InvalidEntryException extends RuntimeException {
    public InvalidEntryException(String message, Throwable cause) {
        super(message, cause);
    }
}
