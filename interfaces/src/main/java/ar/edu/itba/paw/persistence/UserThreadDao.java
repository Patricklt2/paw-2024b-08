package ar.edu.itba.paw.persistence;

import java.util.List;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;

public interface UserThreadDao {
    /**
     * Creates a new UserThread in the DB
     *
     * @param user        The user that is creating the thread.
     * @param title       The thread's title.
     * @param body        The thread's body.
     * @param tags        The thread's tags.
     * @param attachments The thread's attachments.
     * @return The newly created thread.
     * @throws InvalidEntryException If the user doesn't exist.
     * @throws InvalidEntryException If a tag doesn't exist.
     * @throws InvalidEntryException If an attchment doesn't exist.
     * @apiNote The attachments and tags are expected to be already stored.
     */
    UserThread create(final User user, final String title, final String body, final List<Tag> tags,
            final List<Image> attachments, final Community community);

    /**
     * Retrieve a UserThread by its id in the DB
     *
     * @param id The thread's id to search for.
     * @return The thread if found.
     */
    UserThread find(final long id);

    /**
     * Search the threads by text in the DB
     *
     * @param queryText       The text for which hits will be searched for.
     * @param requireAllTerms Indicates whether search will be inclusive or
     *                        exclusive.
     * @return A list of UserThreads.
     */
    List<UserThread> searchByText(final String queryText, final boolean requireAllTerms);

    /**
     * Mark the answer as correct in the DB
     *
     * @param thread The thread that the answer belongs to.
     * @param answer The answer to mark as correct.
     * @implNote The method doesn't check if the answer belongs to the thread.
     *           That's an application logic responsibility (service).
     */
    void markCorrect(final UserThread thread, final UserAnswer answer);

    /**
     * Delete a thread in the DB.
     *
     * @param thread The thread to be deleted.
     */
    void delete(final UserThread thread);

    /**
     * Close a thread in the DB.
     *
     * @param thread The thread to be closed.
     * @throws InvalidEntryException If the thread is already closed.
     */
    void close(final UserThread thread);

    /**
     * Open a thread in the DB.
     *
     * @param thread The thread to be opened.
     */
    void open(final UserThread thread);

    /**
     * Hide a thread in the DB.
     *
     * @param thread The thread to be hidden.
     * @throws InvalidEntryException If the thread is already hidden.
     */
    void hide(final UserThread thread);

    /**
     * Unhide a thread in the DB.
     *
     * @param thread ID of the thread to be unhidden.
     * @throws InvalidEntryException If the thread is already unhidden.
     */
    void unhide(final UserThread thread);

    /**
     * Reports a thread in the DB.
     *
     * @param user           The user that is reporting the thread.
     * @param reportedThread The thread that is being reported.
     * @param reportReason   The reason for the report.
     * @return The newly created report.
     */
    UserThreadReport reportUserThread(final User user, final UserThread reportedThread, final String reportReason);

    /**
     * Retrieves a thread report by its id in the DB.
     *
     * @param id The report's id to search for.
     * @return The report if found.
     */
    UserThreadReport findThreadReport(final long id);

    /**
     * Retrieves the reports of a user's threads by its id in the DB.
     *
     * @param user  The user to search for.
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of reports per page.
     * @return A list of paginated threads' reports.
     */
    Pagination<UserThreadReport> getThreadReportsToUserPaginated(final User user, final int pageNum,
            final int pageSize);

    /**
     * Set the status of a thread report in the DB.
     *
     * @param userThreadReport The report to set the status for.
     * @param status           The status to set.
     */
    void setReportStatus(UserThreadReport userThreadReport, ReportStatus status);

    /**
     * Retrieves a page of threads in the DB, ordered by creation date ascending.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated threads in the specified page.
     */
    Pagination<UserThread> getPaginatedCreatedAtAsc(final int pageNum, final int pageSize);

    /**
     * Retrieves a page of threads in the DB, ordered by creation date descending.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated threads in the specified page.
     */
    Pagination<UserThread> getPaginatedCreatedAtDesc(final int pageNum, final int pageSize);

    /**
     * Retrieves a page of threads in the DB, ordered by answer amount ascending.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated threads in the specified page.
     */
    Pagination<UserThread> getPaginatedAnswerCountAsc(final int pageNum, final int pageSize);

    /**
     * Retrieves a page of threads in the DB, ordered by answer amount descending.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated threads in the specified page.
     */
    Pagination<UserThread> getPaginatedAnswerCountDesc(final int pageNum, final int pageSize);

    /**
     * Retrieves a page of threads in the DB, ordered by correct answer ascending.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated threads in the specified page.
     */
    Pagination<UserThread> getPaginatedHasSolutionAsc(final int pageNum, final int pageSize);

    /**
     * Retrieves a page of threads in the DB, ordered by correct answer descending.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated threads in the specified page.
     */
    Pagination<UserThread> getPaginatedHasSolutionDesc(final int pageNum, final int pageSize);

    /**
     * Retrieves a page of community threads in the DB, ordered by creation date ascending.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @param community The community to search for.
     * @return A list of paginated threads in the specified page.
     */
    Pagination<UserThread> getByCommunityPaginatedCreatedAtAsc(final int pageNum, final int pageSize,
                                                                      Community community);


    /**
     * Retrieves a page of community threads in the DB, ordered by creation date descending.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @param community The community to search for.
     * @return A list of paginated threads in the specified page.
     */
    Pagination<UserThread> getByCommunityPaginatedCreatedAtDesc(final int pageNum, final int pageSize,
                                                                       Community community);

    /**
     * Retrieves a page of community threads in the DB, ordered by answer amount ascending.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @param community The community to search for.
     * @return A list of paginated threads in the specified page.
     */
    Pagination<UserThread> getByCommunityPaginatedAnswerCountAsc(final int pageNum, final int pageSize,
                                                                        Community community);

    /**
     * Retrieves a page of community threads in the DB, ordered by answer amount descending.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @param community The community to search for.
     * @return A list of paginated threads in the specified page.
     */
    Pagination<UserThread> getByCommunityPaginatedAnswerCountDesc(final int pageNum, final int pageSize,
                                                                         Community community);

    /**
     * Retrieves a page of community threads in the DB, ordered by correct answer ascending.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @param community The community to search for.
     * @return A list of paginated threads in the specified page.
     */
    Pagination<UserThread> getByCommunityPaginatedHasSolutionAsc(final int pageNum, final int pageSize,
                                                                        Community community);

    /**
     * Retrieves a page of community threads in the DB, ordered by correct answer descending.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @param community The community to search for.
     * @return A list of paginated threads in the specified page.
     */
    Pagination<UserThread> getByCommunityPaginatedHasSolutionDesc(final int pageNum, final int pageSize,
                                                                  Community community);

    /**
     * Retrieve the threads by the user's id in the DB, ordered by creation date
     * ascending.
     *
     * @param user       The user to search for.
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated threads that the user has created.
     */
    Pagination<UserThread> findByUserPaginatedCreatedAtAsc(final User user, final int pageNum, final int pageSize);

    /**
     * Retrieve the threads by the user's id in the DB, ordered by creation date
     * descending.
     *
     * @param user       The user to search for.
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated threads that the user has created.
     */
    Pagination<UserThread> findByUserPaginatedCreatedAtDesc(final User user, final int pageNum, final int pageSize);

    /**
     * Retrieve the threads by the user's id in the DB, ordered by answer count
     * ascending.
     *
     * @param user       The user to search for.
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated threads that the user has created.
     */
    Pagination<UserThread> findByUserPaginatedAnswerCountAsc(final User user, final int pageNum, final int pageSize);

    /**
     * Retrieve the threads by the user's id in the DB, ordered by answer count
     * descending.
     *
     * @param user       The user to search for.
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated threads that the user has created.
     */
    Pagination<UserThread> findByUserPaginatedAnswerCountDesc(final User user, final int pageNum, final int pageSize);

    /**
     * Retrieve the threads by the user's id in the DB, ordered by correct answer
     * ascending.
     *
     * @param user       The user to search for.
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated threads that the user has created.
     */
    Pagination<UserThread> findByUserPaginatedHasSolutionAsc(final User user, final int pageNum, final int pageSize);

    /**
     * Retrieve the threads by the user's id in the DB, ordered by correct answer
     * descending.
     *
     * @param user       The user to search for.
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated threads that the user has created.
     */
    Pagination<UserThread> findByUserPaginatedHasSolutionDesc(final User user, final int pageNum, final int pageSize);

    /**
     * Retrieves the threads that have all the specified tags in the DB, ordered by
     * creation date ascending
     *
     * @param tags     The tags' ids to search for.
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated threads that have the specified tags.
     * @throws IllegalArgumentException If the tags list is empty.
     */
    Pagination<UserThread> findByTagsIdsPaginatedCreatedAtAsc(final List<Long> tags, final int pageNum,
            final int pageSize);

    /**
     * Retrieves the threads that have all the specified tags in the DB, ordered by
     * creation date descending
     *
     * @param tags     The tags' ids to search for.
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated threads that have the specified tags.
     * @throws IllegalArgumentException If the tags list is empty.
     */
    Pagination<UserThread> findByTagsIdsPaginatedCreatedAtDesc(final List<Long> tags, final int pageNum,
            final int pageSize);

    /**
     * Retrieves the threads that have all the specified tags in the DB, ordered by
     * answer amount ascending
     *
     * @param tags     The tags' ids to search for.
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated threads that have the specified tags.
     * @throws IllegalArgumentException If the tags list is empty.
     */
    Pagination<UserThread> findByTagsIdsPaginatedAnswerCountAsc(final List<Long> tags, final int pageNum,
            final int pageSize);

    /**
     * Retrieves the threads that have all the specified tags in the DB, ordered by
     * answer amount descending
     *
     * @param tags     The tags' ids to search for.
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated threads that have the specified tags.
     * @throws IllegalArgumentException If the tags list is empty.
     */
    Pagination<UserThread> findByTagsIdsPaginatedAnswerCountDesc(final List<Long> tags, final int pageNum,
            final int pageSize);

    /**
     * Retrieves the threads that have all the specified tags in the DB, ordered by
     * correct answer ascending
     *
     * @param tags     The tags' ids to search for.
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated threads that have the specified tags.
     * @throws IllegalArgumentException If the tags list is empty.
     */
    Pagination<UserThread> findByTagsIdsPaginatedHasSolutionAsc(final List<Long> tags, final int pageNum, final int pageSize);

    /**
     * Retrieves the threads that have all the specified tags in the DB, ordered by
     * correct answer descending
     *
     * @param tags     The tags' ids to search for.
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated threads that have the specified tags.
     * @throws IllegalArgumentException If the tags list is empty.
     */
    Pagination<UserThread> findByTagsIdsPaginatedHasSolutionDesc(final List<Long> tags, final int pageNum, final int pageSize);

    /**
     * Retrieve all the open thread reports in the DB.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated thread reports
     */
    Pagination<UserThreadReport> getOpenThreadReportsPaginated(final int pageNum, final int pageSize);

    /**
     * Retrieve all the approved thread reports in the DB.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated thread reports
     */
    Pagination<UserThreadReport> getApprovedThreadReportsPaginated(final int pageNum, final int pageSize);

    /**
     * Retrieve all the rejected thread reports in the DB.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated thread reports
     */
    Pagination<UserThreadReport> getRejectedThreadReportsPaginated(final int pageNum, final int pageSize);

    /**
     * Retrieve all the thread reports in the DB.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated thread reports
     */
    Pagination<UserThreadReport> getAllThreadReportsPaginated(final int pageNum, final int pageSize);

    /**
     * Retrieve a random thread with potential to new answers in the DB.
     * 
     * @apiNote Potential threads must be created in the last week, be open and
     *          visible, have less than 3 answers and no answer marked as correct.
     * @return A random thread, if no thread matches the criteria, null
     */
    UserThread getRandomThread();
}
