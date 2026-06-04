package ar.edu.itba.paw.services;

import java.util.List;

import ar.edu.itba.paw.models.Community;
import ar.edu.itba.paw.models.Languages;
import ar.edu.itba.paw.models.Pagination;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.exceptions.InvalidAttachmentTypeException;
import ar.edu.itba.paw.models.exceptions.NotFoundException;
import ar.edu.itba.paw.models.exceptions.UserExistsException;

public interface UserService {
    /**
     * Add a new user in the service
     *
     * @param email    The user's email.
     * @param password The user's password.
     * @param language The user's browser language. (Will be their default preferred
     *                 language)
     * @return The newly created user.
     * @throws IllegalArgumentException If the email or password is empty.
     * @throws IllegalArgumentException If the email isn't from ITBA.
     * @throws UserExistsException      If the email is already in use.
     */
    User create(String email, String password, Languages language);

    /**
     * Verify an user by the user ID in the service
     *
     * @param user The user to verify.
     * @throws NotFoundException If the user doesn't exist.
     */
    void verifyUser(User user);

    /**
     * Verify a user from a validation token in the service, ensuring it belongs to
     * the given username.
     *
     * @param username The username the token must belong to.
     * @param token    The validation token.
     * @return The verified user.
     * @throws NotFoundException If the token doesn't exist or doesn't belong to the
     *                           username.
     */
    User verifyByToken(String username, String token);

    /**
     * Make an admin by the user ID in the service
     *
     * @param user The user to make admin.
     * @throws NotFoundException If the user doesn't exist.
     */
    void makeAdmin(User user);

    /**
     * Set a user's role by its ID in the service
     *
     * @param user The user to be blocked.
     * @throws NotFoundException If the user doesn't exist.
     */
    void blockUser(User user);

    /**
     * Remove an admin by the user ID in the service
     *
     * @param user The user whose admin will be stripped.
     * @throws NotFoundException If the user doesn't exist.
     */
    void removeAdmin(User user);

    /**
     * Remove a user's role by its ID in the service
     *
     * @param user The user to unblock.
     * @throws NotFoundException If the user doesn't exist.
     */
    void unblockUser(User user);

    /**
     * Set whether a user is an admin in the service. No-op if the user is already
     * in the target state.
     *
     * @param user  The user to update.
     * @param admin Whether the user should be an admin.
     * @throws NotFoundException If the user doesn't exist.
     */
    void setAdmin(User user, boolean admin);

    /**
     * Set whether a user is blocked in the service. No-op if the user is already
     * in the target state.
     *
     * @param user    The user to update.
     * @param blocked Whether the user should be blocked.
     * @throws NotFoundException If the user doesn't exist.
     */
    void setBlocked(User user, boolean blocked);

    /**
     * Retrieve a user by its ID in the service
     *
     * @param id The ID to search for.
     * @return A User if found in the service.
     */
    User findById(long id);

    /**
     * Retrieve a user by its email in the service
     *
     * @param email The email to search for.
     * @return A User if found in the service.
     */
    User findByEmail(String email);

    /**
     * Get the user's hashed password.
     *
     * @param user The user.
     * @return The user's hashed password if found.
     */
    String getPasswordHash(User user);

    /**
     * Get the logged in user.
     *
     * @return The user data if logged in.
     */
    public User getCurrentUser();

    /**
     * Get all the users in the Service.
     *
     * @param start The first index to retrieve.
     * @param limit The upper limit of users to retrieve.
     * @return A List of all the users in the Service.
     */
    Pagination<User> getAllUsersPaginated(final int start, final int limit);

    /**
     * Get all the blocked users in the Service.
     *
     * @param start The first index to retrieve.
     * @param limit The upper limit of users to retrieve.
     * @return A List of all the blocked users in the Service.
     */
    Pagination<User> getAllBlockedUsersPaginated(final int start, final int limit);

    /**
     * Get a page of users in the Service filtered by role.
     *
     * @param role  The role to filter by ({@code blocked}; defaults to all users).
     * @param start The first index to retrieve.
     * @param limit The upper limit of users to retrieve.
     * @return A List of users in the Service for the given role.
     */
    Pagination<User> getUsersByRolePaginated(final String role, final int start, final int limit);

    /**
     * Get all the users in the Service ordered by their score.
     *
     * @param start The first index to retrieve.
     * @param limit The upper limit of users to retrieve.
     * @return A List of all the users in the Service ordered by their score.
     */
    Pagination<User> getAllUsersPaginatedScore(final int start, final int limit);

    /**
     * Get the top 3 scoring users in the Service.
     * 
     * @implNote This method calls {@link #getAllUsersPaginatedScore()}
     *           with <code>start</code> = 0 and <code>limit</code> = 3.
     *
     * @return A List of all the users in the Service ordered by their score.
     */
    List<User> getPodium();

    /**
     * Retrieve a user by its username in the Service
     *
     * @param user The user to search for.
     * @return A User if found in the Service.
     */
    User findByUsername(String user);

    /**
     * Retrieve a user by its username in the Service, or fail.
     *
     * @param user The user to search for.
     * @return A User if found in the Service.
     * @throws NotFoundException If the user doesn't exist.
     */
    User getByUsername(String user);

    /**
     * Returns a list of partial matches on users by email in the Service
     * 
     * @param query The user or users to search for
     * @return A list of the found users
     */
    List<User> searchUsersByText(String query);

    /**
     * Remove a user's profile picture from the Service.
     *
     * @param user User to remove the profile picture from.
     */
    void removeUserPicture(User user);

    /**
     * Set a user's profile picture in the service
     *
     * @param user  User to set the profile picture for.
     * @param image The image that will be used as the profile picture.
     * @throws InvalidAttachmentTypeException If the image isn't supported.
     * @throws IllegalArgumentException       If the image isn't found (unusual).
     */
    void setUserPicture(User user, byte[] image);

    /**
     * Set a user's profile picture in the service
     *
     * @param user  User to set the profile picture for.
     * @param image The image that will be used as the profile picture.
     * @throws IllegalArgumentException If the image isn't found.
     */
    void setUserPicture(User user, long image);

    /**
     * Follow a community in the service
     *
     * @param user      The user to set the community for.
     * @param community The community to be assigned to the user.
     */
    void followCommunity(final User user, final Community community);

    /**
     * Unfollow a community in the service
     *
     * @param user      The user to set the community for.
     * @param community The community to be assigned to the user.
     */
    void unfollowCommunity(final User user, final Community community);

    /**
     * Subscribe a user to a community in the service. No-op if the user is already
     * subscribed.
     *
     * @param user      The user to subscribe.
     * @param community The community to subscribe to.
     */
    void subscribe(final User user, final Community community);

    /**
     * Unsubscribe a user from a community in the service. No-op if the user is not
     * subscribed.
     *
     * @param user      The user to unsubscribe.
     * @param community The community to unsubscribe from.
     */
    void unsubscribe(final User user, final Community community);

    /**
     * Get all the users in a community in the Service.
     *
     * @param start     The first index to retrive.
     * @param limit     The upper limit of users to retrieve.
     * @param community The community to search.
     * @return A List of all the users in the Service ordered by their score.
     */
    Pagination<User> getAllUsersByCommunityPaginated(final int start, final int limit, final Community community);

    /**
     * Set a user's language in the service
     *
     * @param user     The user to set the language for.
     * @param language The language to be set to.
     * @throws IllegalArgumentException If the language is not valid.
     */
    void setPreferredLanguage(final User user, final String language);

    /**
     * Retrieve a list of the supported languages from the service.
     *
     * @return A list of Languages.
     */
    List<Languages> getSupportedLanguages();
}
