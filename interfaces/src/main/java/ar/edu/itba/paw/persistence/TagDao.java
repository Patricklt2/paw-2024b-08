package ar.edu.itba.paw.persistence;

import java.util.List;
import java.util.Optional;

import ar.edu.itba.paw.models.Pagination;
import ar.edu.itba.paw.models.Tag;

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

    //Everything below this line is deprecated and will be deleted in the near future

    /**
     * Retrieve all tags in the DB
     *
     * @return A list of all tags.
     */
    @Deprecated
    List<Tag> getAll();

}
