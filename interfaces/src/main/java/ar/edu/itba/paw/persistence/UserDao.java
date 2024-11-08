package ar.edu.itba.paw.persistence;

import java.util.List;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;

public interface UserDao {
    /**
     * Add a new user in the DB
     *
     * @param email    The user's email.
     * @param password The user's password.
     * @param language The user's browser language. (Will be their default preferred
     *                 language)
     * @return The newly created user.
     * @throws InvalidEntryException If the email is already in use.
     */
    User create(final String email, final String password, Languages language);

    /**
     * Retrieve a user by its ID in the DB
     *
     * @param id The ID to search for.
     * @return A User if found in the DB.
     */
    User find(final long id);

    /**
     * Retrieve a user by its email in the DB
     *
     * @param email The email to search for.
     * @return A User if found in the DB.
     */
    User findByEmail(final String email);

    /**
     * Get all the users in the DB.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of users per page.
     * @return A List of all the users in the db.
     */
    Pagination<User> getAllUsersPaginated(final int pageNum, final int pageSize);

    /**
     * Get all the users in the DB ordered by their score.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of users per page.
     * @return A List of all the users in the db.
     */
    Pagination<User> getAllUsersPaginatedScore(final int pageNum, final int pageSize);

    /**
     * Get all the blocked users in the DB.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of users per page.
     * @return A List of all the blocked users in the db.
     */
    Pagination<User> getAllBlockedUsersPaginated(final int pageNum, final int pageSize);


    /**
     * Get all the users in a community in the DB.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of users per page.
     * @return A List of all the users in a community in the db.
     */
    Pagination<User> getAllUsersByCommunityPaginated(final int pageNum, final int pageSize, final Community community);


    /**
     * Set a user's profile picture in the DB
     *
     * @param user  The user to set the profile picture for.
     * @param image The image that will be used as the profile picture.
     * @throws InvalidEntryException If the image does not exist in the DB
     */
    void setUserPicture(final User user, final Image image);

    /**
     * Retrieve a list of the supported languages from the DB.
     *
     * @return A list of Languages.
     */
    List<Languages> getSupportedLanguages();

    /**
     * Set a user's role in the DB
     *
     * @param user The user to set the role for.
     * @param role The role to be assigned to the user.
     */
    void setUserRole(final User user, final Roles role);

    /**
     * Set a user's community in the DB
     *
     * @param user The user to set the community for.
     * @param community The community to be assigned to the user.
     */
    void setUserCommunity(final User user, final Community community);

    /**
     * Set a user's language in the DB
     *
     * @param user     The user to set the language for.
     * @param language The language to be set to.
     */
    void setPreferredLanguage(final User user, final Languages language);

    /**
     * Remove a user's community in the DB
     *
     * @param user The user to set the community for.
     * @param community The community to be assigned to the user.
     */
    void removeUserCommunity(final User user, final Community community);

    /**
     * Remove a user's role in the DB
     *
     * @param user The user to set the role for.
     * @param role The role to be assigned to the user.
     */
    void removeUserRole(final User user, final Roles role);

    /**
     * Returns a list of partial matches on users by email in the DB
     * 
     * @param query The user or users to search for
     * @return A list of the found users
     */
    public List<User> searchUsersByText(final String query);
}
