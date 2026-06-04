package ar.edu.itba.paw.services;

import ar.edu.itba.paw.models.Community;
import ar.edu.itba.paw.models.Pagination;
import ar.edu.itba.paw.models.User;

import java.util.List;
import java.util.Map;

import ar.edu.itba.paw.models.UserThread;
import ar.edu.itba.paw.models.exceptions.InvalidAttachmentTypeException;
import ar.edu.itba.paw.models.exceptions.CommunityExistsException;
import ar.edu.itba.paw.models.exceptions.NotFoundException;

public interface CommunityService {
    /**
     * Creates a new community with the specified creator, name, image, tags, and
     * description.
     *
     * @param creator     The user creating the community.
     * @param community   The name of the community.
     * @param image       The byte array representing the community image.
     * @param tags        The list of tag names associated with the community.
     * @param description The description of the community.
     * @return The created Community instance.
     * @throws IllegalArgumentException if no valid tags are provided.
     * @throws CommunityExistsException if the community already exists.
     */
    Community create(final User creator, final String community, final byte[] image, final List<String> tags,
            final String description);

    /**
     * Finds a community by its name.
     *
     * @param community The name of the community to search for.
     * @return The found Community instance, or null if no community exists with the
     *         given name.
     */
    Community findByName(String community);

    /**
     * Finds a community by its name, or fail.
     *
     * @param community The name of the community to search for.
     * @return The found Community instance.
     * @throws NotFoundException If no community exists with the given name.
     */
    Community getByName(String community);

    /**
     * Finds an open (non-closed) community by its name, or fail.
     *
     * @param community The name of the community to search for.
     * @return The found, open Community instance.
     * @throws NotFoundException If no community exists with the given name, or it
     *                           is closed.
     */
    Community getOpenByName(String community);

    /**
     * Checks if the specified user is in the specified community in the service.
     * 
     * @param user      The user to check.
     * @param community The community to check.
     * @return If the user is in the community.
     */
    boolean userIsInCommunity(final User user, final Community community);

    /**
     * Sets a new picture for the specified community.
     *
     * @param community The community for which the picture is to be set.
     * @param image     The byte array representing the new community image.
     * @throws InvalidAttachmentTypeException if the image is invalid.
     * @throws IllegalArgumentException       if the community is invalid.
     */
    void setCommunityPicture(final Community community, final byte[] image);

    /**
     * Retrieves a paginated list of all communities.
     *
     * @param start The first index to retrieve.
     * @param limit The upper limit of communities to retrieve.
     * @return A Pagination object containing the list of communities for the
     *         specified page and size.
     */
    Pagination<Community> getAllCommunitiesPaginated(final int start, final int limit);

    /**
     * Retrieves the latest thread of each community.
     *
     * @return A map of Community : UserThread
     */
    Map<Community, UserThread> getOneWeeklyThreadPerCommunity();

    /**
     * Opens the specified community, making it active or accessible.
     *
     * @apiNote If the community is already open, this method has no effect.
     *
     * @param community The community to be opened.
     * @throws IllegalArgumentException if the community is invalid.
     */
    void openCommunity(final Community community);

    /**
     * Closes the specified community, making it inactive or inaccessible.
     *
     * @apiNote If the community is already closed, this method has no effect.
     *
     * @param community The community to be closed.
     * @throws IllegalArgumentException if the community is invalid.
     */
    void closeCommunity(final Community community);

    /**
     * Deletes the specified community from the system.
     *
     * @apiNote If the community does not exist, this method has no effect.
     *
     * @param community The community to be deleted.
     * @throws IllegalArgumentException if the community is invalid.
     */
    void deleteCommunity(final Community community);

    /**
     * Returns a list of partial matches on communities by name in the DB
     *
     * @param query The community or communities to search for
     * @return A list of the found Communities
     */
    List<Community> searchCommunitiesByText(final String query);
}
