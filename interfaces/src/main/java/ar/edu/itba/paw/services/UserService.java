package ar.edu.itba.paw.services;

import java.util.Optional;

import ar.edu.itba.paw.models.Pagination;
import ar.edu.itba.paw.models.Roles;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;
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
     * Set a user's role by its ID in the Service
     *
     * @deprecated Will be turned into a private method in the future.
     * @param id   The ID of the user to set the role for.
     * @param role The role to be assigned to the user.
     */
    @Deprecated(forRemoval = true)
    void setUserRole(long id, Roles role);

    /**
     * Remove a user's role by its ID in the Service
     *
     * @deprecated Will be turned into a private method in the future.
     * @param id   The ID of the user to set the role for.
     * @param role The role to be assigned to the user.
     */
    @Deprecated(forRemoval = true)
    void removeUserRole(long id, Roles role);

    /**
     * Verify an user by the user ID in the service
     *
     * @param id The ID of the user to verify.
     */
    void verifyUser(long id);

    /**
     * Make an admin by the user ID in the Service
     *
     * @param id The ID of the user to make admin.
     */
    void makeAdmin(long id);

    /**
     * Set a user's role by its ID in the Service
     *
     * @param id The ID of the user to be blocked.
     */
    void blockUser(long id);

    /**
     * Remove an admin by the user ID in the Service
     *
     * @param id The ID of the user whose admin will be stripped.
     */
    void removeAdmin(long id);

    /**
     * Remove a user's role by its ID in the Service
     *
     * @param id The ID of the user to unblock.
     */
    void unblockUser(long id);

    /**
     * Retrieve a user by its ID in the service
     *
     * @param id The ID to search for.
     * @return A User if found in the service.
     */
    Optional<User> findById(long id);

    /**
     * Retrieve a user by its email in the service
     *
     * @param email The email to search for.
     * @return A User if found in the service.
     */
    Optional<User> findByEmail(String email);

    /**
     * Get the user's hashed password.
     *
     * @param user The user.
     * @return The user's hashed password if found.
     */
    Optional<String> getPasswordHash(User user);

    /**
     * Get the logged in user.
     *
     * @return The user data if logged in.
     */
    public Optional<User> getCurrentUser();

    /**
     * Get all the users in the Service.
     *
     * @return A List of all the users in the Service.
     */
    Pagination<User> getAllUsersPaginated(final long pageNum, final long pageSize);

    /**
     * Get all the blocked users in the Service.
     *
     * @return A List of all the blocked users in the Service.
     */
    Pagination<User> getAllBlockedUsersPaginated(final long pageNum, final long pageSize);

    /**
     * Retrieve a user by its username in the Service
     *
     * @param user The user to search for.
     * @return A User if found in the Service.
     */
    Optional<User> findByUsername(String user);

    /**
     * Remove a user's profile picture from the Service.
     *
     * @param user User to remove the profile picture from.
     */
    void removeUserPicture(User user);

    /**
     * Set a user's profile picture in the Service
     *
     * @param user  User to set the profile picture for.
     * @param image The image that will be used as the profile picture.
     * @throws InvalidEntryException If the imageId does not exist in the DB
     */
    void setUserPicture(User user, byte[] image);
}
