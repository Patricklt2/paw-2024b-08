package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;

import java.util.List;
import java.util.Map;

public interface CommunityDao {
    /**
     * Creates a new community with the specified creator, name, image, tags, and
     * description.
     *
     * @param creator     The user creating the community.
     * @param community   The name of the community.
     * @param image       The image representing the community.
     * @param tags        The list of tags associated with the community.
     * @param description The description of the community.
     * @return The created Community instance.
     * @throws InvalidEntryException if the creator is not found or if the community
     *                               already exists.
     */
    Community create(final User creator, final String community, final Image image, final List<Tag> tags,
            final String description);

    /**
     * Finds a community by its name.
     *
     * @param community The name of the community to search for.
     * @return The found Community instance, or null if no community exists with the
     *         given name.
     */
    Community findByName(final String community);

    /**
     * Checks if the specified user is in the specified community in the DB.
     * 
     * @param user      The user to check.
     * @param community The community to check.
     * @return If the user is in the community.
     */
    boolean userIsInCommunity(final User user, final Community community);

    /**
     * Updates the image of the specified community.
     *
     * @param community The community to update.
     * @param image     The new image for the community.
     * @throws InvalidEntryException if the community does not exist.
     */
    void setCommunityPicture(final Community community, final Image image);

    /**
     * Opens a community, making it publicly accessible or available.
     *
     * @param community The community to open.
     * @throws InvalidEntryException if the community is already open.
     */
    void openCommunity(final Community community);

    /**
     * Closes a community, restricting its accessibility or availability.
     *
     * @param community The community to close.
     * @throws InvalidEntryException if the community is already closed.
     */
    void closeCommunity(final Community community);

    /**
     * Deletes the specified community from the database.
     *
     * @param community The community to delete.
     * @throws InvalidEntryException if the community does not exist.
     */
    void deleteCommunity(final Community community);

    /**
     * Retrieves all communities in a paginated format.
     *
     * @param start    The first index to retrieve.
     * @param pageSize The upper limit of communities to retrieve.
     * @return A Pagination object containing the list of communities for the
     *         specified page and other pagination data.
     */
    Pagination<Community> getAllCommunitiesPaginated(final int start, final int limit);

    /**
     * Retrieves the latest thread of each community.
     * 
     * @apiNote The thread must have been created in the last week.
     *
     * @return A map of Community : UserThread
     */
    Map<Community, UserThread> getOneWeeklyThreadPerCommunity();

    /**
     * Returns a list of partial matches on communities by name in the DB
     *
     * @param query The community or communities to search for
     * @return A list of the found Communities
     */
    List<Community> searchCommunitiesByText(final String query);
}
