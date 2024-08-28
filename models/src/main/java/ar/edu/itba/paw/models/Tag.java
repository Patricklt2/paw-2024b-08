package ar.edu.itba.paw.models;

import java.util.UUID;

/**
 * Represents a tag.
 */
public class Tag extends Identified<UUID> {
    private final String tag;

    /**
     * @param id  The identifier of the tag.
     * @param tag The tag name.
     */
    public Tag(final UUID id, final String tag) {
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
