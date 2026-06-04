package ar.edu.itba.paw.services;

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
    Image findById(final long id);

    /**
     * Get an image by id in the service, or fail.
     *
     * @param id The image's id to search for.
     * @return The image if found.
     * @throws NotFoundException If the image doesn't exist.
     */
    Image getById(final long id);

    /**
     * Delete an image by id in the service
     *
     * @param id The image's id to delete.
     * @throws NotFoundException If the image does not exist.
     */
    void delete(final long id);

    /**
     * Downscale an image's bytes in the service. Animated GIFs are returned
     * unchanged so the animation isn't lost.
     *
     * @param image The original image bytes.
     * @return The downscaled image bytes (PNG), or the original bytes for GIFs.
     */
    byte[] downscale(final byte[] image);
}
