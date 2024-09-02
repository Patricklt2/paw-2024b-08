package ar.edu.itba.paw.persistence;

import java.util.Optional;

import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;

public interface UserDao {
    /**
     * Add a new user in the DB
     *
     * @param email    The user's email.
     * @param password The user's password.
     * @return The newly created user.
     * @throws InvalidEntryException If the email is already in use.
     */
    User create(String email, String password);

    /**
     * Retrieve an user by its ID in the DB
     *
     * @param id The ID to search for.
     * @return An User if found in the DB.
     */
    Optional<User> findById(long id);

    /**
     * Retrieve an user by its email in the DB
     *
     * @param email The email to search for.
     * @return An User if found in the DB.
     */
    Optional<User> findByEmail(String email);

    /**
     * Verify the user credentials in the DB
     *
     * @hidden
     * @param email    The user's email.
     * @param password The password to verify.
     * @return True if valid, false otherwise.
     */
    boolean verify(String email, String password);
}
