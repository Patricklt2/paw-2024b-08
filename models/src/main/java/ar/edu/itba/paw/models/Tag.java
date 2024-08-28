package ar.edu.itba.paw.models;

/**
 * Represents a tag.
 */
public class Tag extends Identified<Long> {
    private final String tag;

    /**
     * @param id  The identifier of the tag.
     * @param tag The tag name.
     */
    public Tag(final long id, final String tag) {
        super(id);
        this.tag = tag;
    }

    /**
     * @return The tag name.
     */
    public String getTag() {
        return tag;
    }
}
