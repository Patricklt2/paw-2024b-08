package ar.edu.itba.paw.persistence;

import java.util.List;

import ar.edu.itba.paw.models.Tag;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;

public interface TagDao {
    /**
     * Create a tag in the DB.
     *
     * @param tag Tag of the tag that will be created.
     * @return The created tag.
     * @throws InvalidEntryException if tag already exists.
     */
    Tag create(String tag);

    /**
     * Retrieve a tag by its id in the DB.
     *
     * @param id The id to search for.
     * @return A Tag if found.
     */
    Tag find(final long id);

    /**
     * Retrieve a tag by its name in the DB.
     *
     * @param name The name to search for.
     * @return A Tag if found.
     */
    Tag findByName(final String name);

    /**
     * Retrieve all tags in the DB.
     *
     * @return A list of all tags.
     */
    List<Tag> getAll();

    /**
     * Retrieve the top 10 trending tags in the DB.
     *
     * @return A list of the trending tags.
     */
    List<Tag> getTrending();

    /**
     * Delete a tag by its id on the DB.
     *
     * @param tag The tag to be deleted.
     */
    void delete(final Tag tag);

    /**
     * Retrieve a list of existing tags by a list of tags in the DB.
     *
     * @param tags List of tags that will be retrieved from the db if they exist
     * @return List of existing tags
     */
    List<Tag> getTags(List<String> tags);
}
