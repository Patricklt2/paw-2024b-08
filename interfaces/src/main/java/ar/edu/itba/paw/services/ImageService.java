package ar.edu.itba.paw.services;

import java.util.Optional;

import ar.edu.itba.paw.models.Image;

public interface ImageService {
    /**
     * Creates a new image in the service
     * 
     * @implNote This method should only be called within another service
     *
     * @param image The image to be created.
     * @return The newly created image.
     * @throws IllegalArgumentException If the bytes do not represent an image.
     */
    Image create(final byte[] image);

    /**
     * Get the image by id in the service
     *
     * @param id The image's id to search for.
     * @return The image if found.
     */
    Optional<Image> findById(final long id);

    /**
     * Delete the image by id in the service
     *
     * @param id The image's id to search for.
     * @throws IllegalArgumentException If the image does not exist.
     */
    void delete(final long id);
}
