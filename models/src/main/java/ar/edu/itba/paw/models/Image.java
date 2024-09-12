package ar.edu.itba.paw.models;

import java.util.Arrays;
import java.util.Objects;

/**
 * Represents an image.
 */
public class Image extends Identified<Long> {
    private final byte[] content;

    /**
     * @param id    The identifier of the image.
     * @param image The image content.
     */
    public Image(final long id, final byte[] image) {
        super(id);
        this.content = image;
    }

    /**
     * @return The image content.
     */
    public byte[] getContent() {
        return content;
    }

    /**
     * @implNote Super slow equals method, checks both image contents are equal.
     *           DON'T USE THIS IN PRODUCTION.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;

        if (!(super.equals(obj) && obj instanceof Image other))
            return false;

        return Arrays.equals(content, other.getContent());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId());
    }

    @Override
    public String toString() {
        return String.format("%s[ id=%s ]", getClass().getSimpleName(), getId().toString());
    }
}
