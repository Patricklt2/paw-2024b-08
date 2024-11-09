package ar.edu.itba.paw.persistence;

import java.util.List;

import ar.edu.itba.paw.models.Community;
import ar.edu.itba.paw.models.Image;
import ar.edu.itba.paw.models.Pagination;
import ar.edu.itba.paw.models.Tag;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.UserArticle;
import ar.edu.itba.paw.models.UserArticleReport;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;

public interface UserArticleDao {
    /**
     * Creates a new UserArticle in the DB.
     *
     * @param user        The user that is creating the article.
     * @param title       The article's title.
     * @param body        The article's body.
     * @param tags        The article's tags.
     * @param attachments The article's attachments.
     * @param community   The article's community.
     * @return The newly created UserArticle.
     * @throws InvalidEntryException If an error happens while creating the article.
     * @apiNote The attachments and tags are expected to be already stored.
     */
    UserArticle create(final User user, final String title, final String body, final List<Tag> tags,
            final List<Image> attachments, final Community community);

    /**
     * Retrieve a UserArticle by its ID in the DB.
     * 
     * @param id The ID to search for.
     * @return The article if found.
     */
    UserArticle find(final long id);

    /**
     * Hide an article in the DB.
     *
     * @param article The article to hide.
     * @throws InvalidEntryException If the article is already hidden.
     */
    void hide(final UserArticle article);

    /**
     * Unhide an article in the DB.
     *
     * @param article The article to unhide.
     * @throws InvalidEntryException If the article is already unhidden.
     */
    void unhide(final UserArticle article);

    /**
     * Report an article in the DB.
     *
     * @param user    The user that is reporting the article.
     * @param article The article to report.
     * @param reason  The reason for the report.
     * @return The newly created UserArticleReport.
     * @throws InvalidEntryException If the report already exists in the DB.
     */
    UserArticleReport report(final User user, final UserArticle article, final String reason);

    /**
     * Retrieves a page of community articles in the DB, ordered by creation date
     * ascending.
     *
     * @param community The community to search for.
     * @param pageNum   The page number to retrieve (1-indexed).
     * @param pageSize  The number of articles per page.
     * @return A list of paginated articles in the specified page.
     */
    Pagination<UserArticle> getByCommunityPaginatedCreatedAtAsc(final Community community, final int pageNum,
            final int pageSize);

    /**
     * Retrieves a page of community articles in the DB, ordered by creation date
     * descending.
     *
     * @param community The community to search for.
     * @param pageNum   The page number to retrieve (1-indexed).
     * @param pageSize  The number of articles per page.
     * @return A list of paginated articles in the specified page.
     */
    Pagination<UserArticle> getByCommunityPaginatedCreatedAtDesc(final Community community,
            final int pageNum, final int pageSize);
}
