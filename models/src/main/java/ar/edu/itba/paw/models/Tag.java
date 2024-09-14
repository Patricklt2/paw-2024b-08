package ar.edu.itba.paw.models;

import java.util.Objects;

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

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;

        if (!(super.equals(obj) && obj instanceof Tag other))
            return false;

        return Objects.equals(tag, other.getTag());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId(), tag);
    }

    @Override
    public String toString() {
        return String.format("%s[id=%s, tag=%s]", getClass().getSimpleName(), getId().toString(), tag);
    }
}
