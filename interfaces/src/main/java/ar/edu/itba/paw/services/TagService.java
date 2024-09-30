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
     * Get the tags that are bound to a parent Tag ( Could be a category ) in the
     * Service.
     *
     * @param parentTag The tag for which all direct children will be retrieved.
     * @return The list of tags.
     */
    @Deprecated(forRemoval = true)
    List<Tag> getChildTagsByParentTag(Tag parentTag);

    /**
     * Get the top level tags (Could be a category) in the Service.
     *
     * @return The list of tags.
     */
    @Deprecated(forRemoval = true)
    List<Tag> getTopLevelTags();

    /**
     * Retrieve all tags in the Service
     * 
     * @deprecated Use {@link #getAll()} instead.
     * @param pageNum  Page number required.
     * @param pageSize Maximum page size.
     * @return A list of all tags paginated.
     * @throws IllegalArgumentException If pageSize or pageNum < 1.
     */
    @Deprecated(forRemoval = true)
    Pagination<Tag> getAllPaginated(final int pageNum, final int pageSize);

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
     * Set a tag hierarchy in the Service.
     *
     * @param childTag    Tag that will be assigned a parent.
     * @param categoryTag Category Tag that will be the parent of the child tag.
     * @throws TagHierarchyException If either of the tags don't exist or the
     *                               hierarchy already exists.
     */
    @Deprecated(forRemoval = true)
    void setTagHierarchy(Tag childTag, Tag categoryTag);

    /**
     * Remove a tag hierarchy in the Service.
     *
     * @param childTag    Tag whose parent will be removed.
     * @param categoryTag Parent category tag that will be removed from the child.
     */
    @Deprecated(forRemoval = true)
    void removeTagHierarchy(Tag childTag, Tag categoryTag);

    /**
     * Retrieve a list of existing tags by a list of tags in the Service
     *
     * @param tags List of tags that will be retrieved from the Service if they exist
     * @return List of existing tags
     */
    List<Tag> getTags(List<String> tags);
}
