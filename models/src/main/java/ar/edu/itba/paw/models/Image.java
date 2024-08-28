package ar.edu.itba.paw.models;

/**
 * Represents an image.
 */
public class Image extends Identified<Long> {
    private final Byte[] content;

    /**
     * @param id    The identifier of the image.
     * @param image The image content.
     */
    public Image(final long id, final Byte[] image) {
        super(id);
        this.content = image;
    }

    /**
     * @return The image content.
     */
    public Byte[] getContent() {
        return content;
    }
}
