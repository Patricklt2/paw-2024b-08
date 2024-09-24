package ar.edu.itba.paw.services;

import java.util.List;
import java.util.Optional;

import ar.edu.itba.paw.models.Pagination;
import ar.edu.itba.paw.models.Tag;
import ar.edu.itba.paw.models.exceptions.TagExistsException;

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
     * Get the tags that are bound to a parent Tag ( Could be a category )  in the Service.
     *
     * @param parentTag The tag for which all direct children will be retrieved.
     * @return The list of tags.
     */
    List<Tag> getChildTagsByParentTag(Tag parentTag);

    /**
     * Get the top level tags ( Could be a category )  in the Service.
     *
     * @return The list of tags.
     */
    List<Tag> getTopLevelTags();

    /**
     * Retrieve all tags in the Service
     * 
     * @param pageNum  Page number required.
     * @param pageSize Maximum page size.
     * @return A list of all tags paginated.
     * @throws IllegalArgumentException If pageSize or pageNum < 1.
     */
    Pagination<Tag> getAllPaginated(final int pageNum, final int pageSize);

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
}
