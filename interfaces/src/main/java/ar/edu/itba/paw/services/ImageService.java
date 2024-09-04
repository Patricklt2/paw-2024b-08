package ar.edu.itba.paw.services;

import java.util.Optional;

import ar.edu.itba.paw.models.Image;
import ar.edu.itba.paw.models.exceptions.InvalidAttachmentTypeException;
import ar.edu.itba.paw.models.exceptions.NotFoundException;

public interface ImageService {
    /**
     * Creates a new image in the service
     * 
     * @implNote This method should only be called within another service
     *
     * @param image The image to be created.
     * @return The newly created image.
     * @throws InvalidAttachmentTypeException If the bytes don't represent an image.
     */
    Image create(final byte[] image);

    /**
     * Get an image by id in the service
     *
     * @param id The image's id to search for.
     * @return The image if found.
     */
    Optional<Image> findById(final long id);

    /**
     * Delete an image by id in the service
     *
     * @param id The image's id to delete.
     * @throws NotFoundException If the image does not exist.
     */
    void delete(final long id);
}
