package ar.edu.itba.paw.models.exceptions;

public class TagExistsException extends RuntimeException {
    public TagExistsException(Throwable cause) {
        super("Tag with that tag already exists", cause);
    }
}
