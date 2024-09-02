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

    @Override
    public boolean equals(final Object o){
        if(this == o)
            return true;

        if (!(o instanceof Image other)) {
            return false;
        }

        return Objects.equals(this.getId(), other.getId()) &&
                Arrays.equals(this.getContent(), other.getContent());
    }
}
