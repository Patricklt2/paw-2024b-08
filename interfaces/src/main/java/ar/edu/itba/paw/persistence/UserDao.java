package ar.edu.itba.paw.persistence;

import java.util.List;
import java.util.Optional;

import ar.edu.itba.paw.models.Pagination;
import ar.edu.itba.paw.models.Roles;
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
     * Retrieve a user by its ID in the DB
     *
     * @param id The ID to search for.
     * @return A User if found in the DB.
     */
    Optional<User> findById(long id);

    /**
     * Set a user's role by its ID in the DB
     *
     * @param id   The ID of the user to set the role for.
     * @param role The role to be assigned to the user.
     */
    void setUserRole(long id, Roles role);

    /**
     * Remove a user's role by its ID in the DB
     *
     * @param id   The ID of the user to set the role for.
     * @param role The role to be assigned to the user.
     */
    void removeUserRole(long id, Roles role);

    /**
     * Retrieve a user by its email in the DB
     *
     * @param email The email to search for.
     * @return A User if found in the DB.
     */
    Optional<User> findByEmail(String email);

    /**
     * Get the user's hashed password.
     *
     * @param id The user's id.
     * @return The user's hashed password if found.
     */
    Optional<String> getPasswordHash(long id);

    /**
     * Get all the users in the DB.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of users per page.
     * @return A List of all the users in the db.
     */
    Pagination<User> getAllUsersPaginated(final long pageNum, final long pageSize);

    /**
     * Get all the blocked users in the DB.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of users per page.
     * @return A List of all the blocked users in the db.
     */
    Pagination<User> getAllBlockedUsersPaginated(final long pageNum, final long pageSize);

    /**
     * Set a user's profile picture in the DB
     *
     * @param userId ID of user to set the profile picture for.
     * @param imageId ID of the image that will be used as the profile picture.
     * @throws InvalidEntryException If the imageId does not exist in the DB
     */
    void setUserPicture(long userId, long imageId);

    /**
     * Returns a list of partial matches on users by email in the DB
     * @param query The user or users to search for
     * @return A list of the found users
     */
    public List<User> searchUsersByText(final String query);
}
