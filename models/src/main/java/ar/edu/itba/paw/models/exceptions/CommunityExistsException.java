package ar.edu.itba.paw.models.exceptions;

public class CommunityExistsException extends RuntimeException {
    public CommunityExistsException(Throwable cause) {
        super("Community with that name already exists", cause);
    }
}
