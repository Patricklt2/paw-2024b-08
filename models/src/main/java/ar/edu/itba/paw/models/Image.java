package ar.edu.itba.paw.models;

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
}
