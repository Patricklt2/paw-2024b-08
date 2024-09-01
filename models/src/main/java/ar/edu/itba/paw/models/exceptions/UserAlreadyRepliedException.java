package ar.edu.itba.paw.models.exceptions;

public class UserAlreadyRepliedException extends RuntimeException {
    public UserAlreadyRepliedException(String message, Throwable cause) {
        super(message, cause);
    }
}
