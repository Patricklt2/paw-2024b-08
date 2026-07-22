package ar.edu.itba.paw.services;

import java.util.List;

import ar.edu.itba.paw.models.Community;
import ar.edu.itba.paw.models.Pagination;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.UserArticle;
import ar.edu.itba.paw.models.exceptions.InvalidAttachmentTypeException;
import ar.edu.itba.paw.models.exceptions.NotFoundException;

public interface UserArticleService {
    /**
     * Creates a new UserArticle in the service.
     *
     * @param user        The user that is creating the article.
     * @param title       The article's title.
     * @param body        The article's body.
     * @param tags        The article's tags.
     * @param attachments The article's attachments.
     * @param community   The article's community.
     * @return The newly created UserArticle.
     * @throws IllegalArgumentException       If title or body are empty.
     * @throws IllegalArgumentException       If no valid tags are provided.
     * @throws IllegalArgumentException       If the community is empty.
     * @throws InvalidAttachmentTypeException If an attachment isn't an image.
     * @throws NotFoundException              If the community doesn't exist.
     * @throws NotFoundException              If the user, tag or image doesn't
     *                                        exist in the DB (most probably User).
     */
    UserArticle create(final User user, final String title, final String body, final List<String> tags,
            final List<byte[]> attachments, final String community);

    /**
     * Retrieve a UserArticle by its ID in the service.
     *
     * @param id The ID to search for.
     * @return The article if found.
     */
    UserArticle find(final long id);

    /**
     * Retrieve a visible UserArticle by its ID in the service, or fail.
     *
     * @param id The ID to search for.
     * @return The article if found and visible.
     * @throws NotFoundException If the article doesn't exist or is hidden.
     */
    UserArticle getVisibleById(final long id);

    /**
     * Hide an article in the service.
     *
     * @param article The article to hide.
     * @throws IllegalArgumentException If the article is already hidden.
     */
    void hide(final UserArticle article);

    /**
     * Unhide an article in the service.
     *
     * @param article The article to unhide.
     * @throws IllegalArgumentException If the article is already unhidden.
     */
    void unhide(final UserArticle article);

    /**
     * Retrieves a page of community articles in the service, in the given order.
     *
     * @param community The community to search for.
     * @param start     The first index to retrieve.
     * @param limit     The upper limit of articles to retrieve.
     * @param order     The ordering key ({@code older}; defaults to newest first).
     * @return A list of paginated articles in the specified page.
     */
    Pagination<UserArticle> getByCommunityPaginated(final Community community, final int start, final int limit,
            final String order);

    /**
     * Retrieves a page of community articles in the service, resolving the
     * community by name, in the given order.
     *
     * @param communityName The name of the community to search for.
     * @param start         The first index to retrieve.
     * @param limit         The upper limit of articles to retrieve.
     * @param order         The ordering key ({@code older}; defaults to newest
     *                      first).
     * @return A list of paginated articles in the specified page.
     * @throws NotFoundException If the community doesn't exist.
     */
    Pagination<UserArticle> getByCommunityNamePaginated(final String communityName, final int start, final int limit,
            final String order);

    /**
     * Retrieves a page of community articles in the service, ordered by creation
     * date ascending.
     *
     * @param community The community to search for.
     * @param start     The first index to retrieve.
     * @param limit     The upper limit of articles to retrieve.
     * @return A list of paginated articles in the specified page.
     */
    Pagination<UserArticle> getByCommunityPaginatedCreatedAtAsc(final Community community, final int start,
            final int limit);

    /**
     * Retrieves a page of community articles in the service, ordered by creation
     * date descending.
     *
     * @param community The community to search for.
     * @param start     The first index to retrieve.
     * @param limit     The number of articles per page.
     * @return A list of paginated articles in the specified page.
     */
    Pagination<UserArticle> getByCommunityPaginatedCreatedAtDesc(final Community community, final int start,
            final int limit);

    /**
     * Returns a list of partial matches on Articles by name in the Service
     *
     * @param query The Article or Articles to search for
     * @return A list of the found Articles
     */
    List<UserArticle> searchArticlesByText(final String query);
}
