package ar.edu.itba.paw.persistence;

import java.util.List;
import java.util.Optional;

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
     *
     * @return A list of all tags.
     */
    List<Tag> getAll();
}
