package ar.edu.itba.paw.models;

/**
 * Represents an image.
 * 
 * @implNote I actually have no idea what type should an image be.
 */
public class Image extends Identified<String> {
    private final String content;

    /**
     * @param id    The identifier of the image.
     * @param image The image content.
     */
    public Image(final String id, final String image) {
        super(id);
        this.content = image;
    }

    /**
     * @return The image content.
     */
    public String getContent() {
        return content;
    }
}
