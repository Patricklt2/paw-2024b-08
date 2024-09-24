package ar.edu.itba.paw.persistence;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import ar.edu.itba.paw.models.Pagination;
import ar.edu.itba.paw.models.Tag;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;

public interface TagDao {
    /**
     * Retrieve a tag by its id in the DB
     *
     * @param id The id to search for.
     * @return A Tag if found.
     */
    Optional<Tag> findById(long id);

    /**
     * Retrieve a tag by its name in the DB
     *
     * @param name The name to search for.
     * @return A Tag if found.
     */
    Optional<Tag> findByName(String name);

    /**
     * Retrieve all tags in the DB
     *
     * @param pageNum  Page number required.
     * @param pageSize Maximum page size.
     * @return A list of all tags paginated.
     */
    Pagination<Tag> getAllPaginated(final int pageNum, final int pageSize);

    /**
     * Get the tags that are bound to a parent Tag ( Could be a category )  in the DB.
     *
     * @param parentTagId ID of the tag for which all direct children will be retrieved.
     * @return The list of tags.
     */
    List<Tag> getChildTagsByParentId(final long parentTagId);

    /**
     * Get the top level tags ( Could be a category )  in the DB.
     *
     * @return The list of tags.
     */
    List<Tag> getTopLevelTags();

    /**
     * Create a tag in the DB.
     *
     * @param tag Tag of the tag that will be created.
     * @return The created tag.
     * @throws InvalidEntryException if tag already exists.
     */
    Tag create(String tag);

    /**
     * Delete a tag by its id on the DB.
     *
     * @param id The id of the tag to be deleted.
     */
    void deleteTagById(final long id);
}
