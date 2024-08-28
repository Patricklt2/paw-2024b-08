package ar.edu.itba.paw.models.exceptions;

public class UserExists extends RuntimeException {
    public UserExists(Throwable cause) {
        super("User with that email already exists", cause);
    }
}
