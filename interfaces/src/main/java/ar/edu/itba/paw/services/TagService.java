package ar.edu.itba.paw.services;

import java.util.List;

import ar.edu.itba.paw.models.Tag;
import ar.edu.itba.paw.models.exceptions.TagExistsException;

public interface TagService {
    /**
     * Retrieve a tag by its id in the service
     *
     * @param id The id to search for.
     * @return A Tag if found.
     */
    Tag findById(long id);

    /**
     * Retrieve a tag by its name in the service
     *
     * @param name The name to search for.
     * @return A Tag if found.
     */
    Tag findByName(String name);

    /**
     * Get a tag by its name in the service
     *
     * @param name The name to search for.
     * @return A Tag if found.
     * @throws NotFoundException if tag is missing.
     */
    Tag getByName(String name);

    /**
     * Retrieve all tags in the service
     *
     * @return A list of all tags.
     */
    List<Tag> getAll();

    /**
     * Retrieve the top 10 trending tags in the service
     *
     * @return A list of the trending tags.
     */
    List<Tag> getTrending();

    /**
     * Retrieve either the trending tags or all tags in the service.
     *
     * @param trending Whether to retrieve only the trending tags.
     * @return A list of tags.
     */
    List<Tag> list(final boolean trending);

    /**
     * Create a tag in the Service.
     *
     * @param tag Tag of the tag that will be created.
     * @return The created tag.
     * @throws TagExistsException If tag already exists.
     */
    Tag create(String tag);

    /**
     * Delete a tag in the service
     *
     * @param id The tag to be deleted.
     */
    void deleteTag(final Tag tag);

    /**
     * Retrieve a list of existing tags by a list of tags in the service
     *
     * @param tags List of tags that will be retrieved from the service if they
     *             exist
     * @return List of existing tags
     */
    List<Tag> getTags(List<String> tags);
}
