package ar.edu.itba.paw.services;

import java.util.List;
import java.util.Optional;

import ar.edu.itba.paw.models.Pagination;
import ar.edu.itba.paw.models.Tag;
import ar.edu.itba.paw.models.exceptions.TagExistsException;
import ar.edu.itba.paw.models.exceptions.TagHierarchyException;

public interface TagService {
    /**
     * Retrieve a tag by its id in the service
     *
     * @param id The id to search for.
     * @return A Tag if found.
     */
    Optional<Tag> findById(long id);

    /**
     * Retrieve a tag by its name in the service
     *
     * @param name The name to search for.
     * @return A Tag if found.
     */
    Optional<Tag> findByName(String name);

    /**
     * Retrieve all tags in the service
     *
     * @return A list of all tags.
     */
    List<Tag> getAll();

    /**
     * Create a tag in the Service.
     *
     * @param tag Tag of the tag that will be created.
     * @return The created tag.
     * @throws TagExistsException If tag already exists.
     */
    Tag create(String tag);

    /**
     * Delete a tag by its id on the DB.
     *
     * @param id The id of the tag to be deleted.
     */
    void deleteTagById(final long id);

    /**
     * Retrieve a list of existing tags by a list of tags in the Service
     *
     * @param tags List of tags that will be retrieved from the Service if they exist
     * @return List of existing tags
     */
    List<Tag> getTags(List<String> tags);
}
