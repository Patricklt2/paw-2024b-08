package ar.edu.itba.paw.persistence;

import java.util.List;
import java.util.Optional;

import ar.edu.itba.paw.models.Tag;

public interface TagDao {
    /**
     * Retrieve a tag by its id
     *
     * @param id The id to search for.
     * @return A Tag if found in the DB.
     */
    Optional<Tag> findById(long id);

    /**
     * Retrieve a tag by its name
     *
     * @param name The name to search for.
     * @return A Tag if found in the DB.
     */
    Optional<Tag> findByName(String name);

    /**
     * Retrieve all tags
     *
     * @return A list of all tags in the DB.
     */
    List<Tag> getAll();
}
