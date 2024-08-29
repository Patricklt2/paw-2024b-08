package ar.edu.itba.paw.models.exceptions;

public class UserExistsException extends RuntimeException {
    public UserExistsException(Throwable cause) {
        super("User with that email already exists", cause);
    }
}
