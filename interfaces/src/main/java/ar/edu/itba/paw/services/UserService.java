package ar.edu.itba.paw.services;

import java.util.Optional;

import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.exceptions.UserExistsException;

public interface UserService {
    /**
     * Add a new user in the service
     *
     * @param email    The user's email.
     * @param password The user's password.
     * @return The newly created user.
     * @throws IllegalArgumentException If the email or password is empty.
     * @throws IllegalArgumentException If the email isn't from ITBA.
     * @throws UserExistsException      If the email is already in use.
     */
    User create(String email, String password);

    /**
     * Retrieve an user by its ID in the service
     *
     * @param id The ID to search for.
     * @return An User if found in the service.
     */
    Optional<User> findById(long id);

    /**
     * Retrieve an user by its email in the service
     *
     * @param email The email to search for.
     * @return An User if found in the service.
     */
    Optional<User> findByEmail(String email);

    /**
     * Verify the user credentials in the service
     *
     * @hidden
     * @param email    The user's email.
     * @param password The password to verify.
     * @return True if valid, false otherwise.
     */
    boolean verify(String email, String password);
}
