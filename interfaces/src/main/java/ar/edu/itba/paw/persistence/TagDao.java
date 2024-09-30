package ar.edu.itba.paw.persistence;

import java.util.List;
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
     * @deprecated Use {@link #getAll()} instead.
     * @param pageNum  Page number required.
     * @param pageSize Maximum page size.
     * @return A list of all tags paginated.
     */
    @Deprecated(forRemoval = true)
    Pagination<Tag> getAllPaginated(final int pageNum, final int pageSize);

    /**
     * Retrieve all tags in the DB
     *
     * @return A list of all tags.
     */
    List<Tag> getAll();

    /**
     * Get the tags that are bound to a parent Tag (Could be a category) in the DB.
     *
     * @param parentTagId ID of the tag for which all direct children will be
     *                    retrieved.
     * @return The list of tags.
     */
    @Deprecated(forRemoval = true)
    List<Tag> getChildTagsByParentId(final long parentTagId);

    /**
     * Get the top level tags ( Could be a category ) in the DB.
     *
     * @return The list of tags.
     */
    @Deprecated(forRemoval = true)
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

    /**
     * Set a tag hierarchy in the DB.
     *
     * @param childTag    Tag that will be assigned a parent.
     * @param categoryTag Category Tag that will be the parent of the child tag.
     * @throws InvalidEntryException If either of the tags don't exist or the
     *                               hierarchy already exists.
     */
    @Deprecated(forRemoval = true)
    void setTagHierarchy(Tag childTag, Tag categoryTag);

    /**
     * Remove a tag hierarchy in the DB.
     *
     * @param childTag    Tag whose parent will be removed.
     * @param categoryTag Parent category tag that will be removed from the child.
     */
    @Deprecated(forRemoval = true)
    void removeTagHierarchy(Tag childTag, Tag categoryTag);

    /**
     * Retrieve a list of existing tags by a list of tags in the DB
     *
     * @param tags List of tags that will be retrieved from the db if they exist
     * @return List of existing tags
     */
    List<Tag> getTags(List<String> tags);
}
