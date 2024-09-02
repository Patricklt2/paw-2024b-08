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
    public boolean equals(final Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        Tag tag = (Tag) o;
        return Objects.equals(this.getId(), tag.getId()) &&
                Objects.equals(this.tag, tag.tag);
    }
}
