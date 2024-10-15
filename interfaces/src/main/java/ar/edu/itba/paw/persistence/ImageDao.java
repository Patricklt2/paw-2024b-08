package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.Image;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;

public interface ImageDao {
    /**
     * Creates a new image in the DB
     *
     * @param image The image to be created.
     * @return The newly created image.
     */
    Image create(final byte[] image);

    /**
     * Get the image by id in the DB
     *
     * @param id The image's id to search for.
     * @return The image if found.
     */
    Image find(final long id);

    /**
     * Delete the image in the DB
     *
     * @param image The image to search for.
     * @throws InvalidEntryException If the image does not exist or is still in use.
     */
    void delete(final Image image);
}
