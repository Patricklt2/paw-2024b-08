package ar.edu.itba.paw.persistence.exceptions;

public class InvalidEntry extends RuntimeException {
    public InvalidEntry(String message, Throwable cause) {
        super(message, cause);
    }
}
