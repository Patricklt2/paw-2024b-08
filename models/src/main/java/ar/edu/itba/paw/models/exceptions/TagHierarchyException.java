package ar.edu.itba.paw.models.exceptions;

public class TagHierarchyException extends RuntimeException {
  public TagHierarchyException(Throwable cause) {
    super("Either one of the tags does not exist or the hierarchy already exists.", cause);
  }
}
