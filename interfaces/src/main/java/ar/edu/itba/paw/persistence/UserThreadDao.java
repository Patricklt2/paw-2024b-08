package ar.edu.itba.paw.persistence;

import java.util.List;
import java.util.Optional;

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
     * @throws IllegalStateException If the generated key is not found.
     * @throws InvalidEntryException If a tag doesn't exist.
     * @throws InvalidEntryException If an attchment doesn't exist.
     * @implNote The attachments and tags are expected to be already stored.
     */
    UserThread create(final UserWithoutRoles user, final String title, final String body, final List<Tag> tags,
            final List<Image> attachments);

    /**
     * Retrieve a UserThread by its id in the DB
     *
     * @param id The thread's id to search for.
     * @return The thread if found.
     */
    Optional<UserThread> findById(final long id);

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
     * Retrieves the threads that have all the specified tags in the DB
     *
     * @deprecated Use the new sorted methods instead (for example,
     *             {@link #findByTagsIdsPaginatedCreatedAtDesc(List<Long>, int,
     *             int)}).
     * @param tags     The tags' ids to search for.
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated threads that have the specified tags.
     * @throws IllegalArgumentException If the tags list is empty.
     */
    @Deprecated(forRemoval = true)
    Pagination<UserThread> findByTagsIdsPaginated(final List<Long> tags, final int pageNum, final int pageSize);

    /**
     * Retrieve the threads by the user's id in the DB
     *
     * @deprecated Use the new sorted methods instead (for example,
     *             {@link #findByUserIdPaginatedCreatedAtDesc(long, int, int)}).
     * @param id       The user's id to search for.
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated threads that the user has created.
     */
    @Deprecated(forRemoval = true)
    Pagination<UserThread> findByUserIdPaginated(final long id, final int pageNum, final int pageSize);

    /**
     * Retrieves a page of the most recent threads in the DB
     *
     * @deprecated Use the new sorted methods instead (for example,
     *             {@link #getPaginatedCreatedAtDesc(int, int)}).
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated threads in the specified page.
     */
    @Deprecated(forRemoval = true)
    Pagination<UserThread> getPaginated(final int pageNum, final int pageSize);

    /**
     * Marks the answer as correct in the DB
     *
     * @param thread The thread that the answer belongs to.
     * @param answer The answer to mark as correct.
     * @implNote The method doesn't check if the answer belongs to the thread.
     *           That's an application logic responsibility (service).
     */
    void markCorrect(final UserThread thread, final UserAnswer answer);

    /**
     * Deletes a thread in the DB.
     *
     * @param threadId ID of the thread to be deleted.
     */
    void deleteByThreadId(final long threadId);

    /**
     * Closes a thread in the DB.
     *
     * @param threadId ID of the thread to be closed.
     * @throws InvalidEntryException If the thread is already closed.
     */
    void closeThreadById(final long threadId);

    /**
     * Open a thread in the DB.
     *
     * @param threadId ID of the thread to be opened.
     */
    void openThreadById(final long threadId);

    /**
     * Hide a thread in the DB.
     *
     * @param threadId ID of the thread to be hidden.
     * @throws InvalidEntryException If the thread is already hidden.
     */
    void hideThreadById(final long threadId);

    /**
     * Unhides a thread in the DB.
     *
     * @param threadId ID of the thread to be unhidden.
     */
    void unhideThreadById(final long threadId);

    /**
     * Reports a thread in the DB.
     *
     * @param user           The user that is reporting the thread.
     * @param reportedThread The thread that is being reported.
     * @param reportReason   The reason for the report.
     * @return The newly created report.
     */
    UserThreadReport reportUserThread(final UserWithoutRoles user, final UserThread reportedThread,
            final String reportReason);

    /**
     * Retrieves a page of thread reports in the DB.
     *
     * @deprecated Use the new filtered methods instead (for example,
     *             {@link #getOpenThreadReportsPaginated(int, int)}).
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of reports per page.
     * @return A list of paginated thread reports.
     */
    @Deprecated(forRemoval = true)
    Pagination<UserThreadReport> getThreadReportsPaginated(final int pageNum, final int pageSize);

    /**
     * Retrieves a thread report by its id in the DB.
     *
     * @param reportId The report's id to search for.
     * @return The report if found.
     */
    Optional<UserThreadReport> getThreadReportById(final long reportId);

    /**
     * Retrieves the reports of a user's threads by its id in the DB.
     *
     * @param userId   The user's id to search for.
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of reports per page.
     * @return A list of paginated threads' reports.
     */
    Pagination<UserThreadReport> getThreadReportsToUserIdPaginated(final long userId, final int pageNum,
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
     * Retrieve the threads by the user's id in the DB, ordered by creation date
     * ascending.
     *
     * @param id       The user's id to search for.
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated threads that the user has created.
     */
    Pagination<UserThread> findByUserIdPaginatedCreatedAtAsc(final long id, final int pageNum, final int pageSize);

    /**
     * Retrieve the threads by the user's id in the DB, ordered by creation date
     * descending.
     *
     * @param id       The user's id to search for.
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated threads that the user has created.
     */
    Pagination<UserThread> findByUserIdPaginatedCreatedAtDesc(final long id, final int pageNum, final int pageSize);

    /**
     * Retrieve the threads by the user's id in the DB, ordered by answer count
     * ascending.
     *
     * @param id       The user's id to search for.
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated threads that the user has created.
     */
    Pagination<UserThread> findByUserIdPaginatedAnswerCountAsc(final long id, final int pageNum, final int pageSize);

    /**
     * Retrieve the threads by the user's id in the DB, ordered by answer count
     * descending.
     *
     * @param id       The user's id to search for.
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated threads that the user has created.
     */
    Pagination<UserThread> findByUserIdPaginatedAnswerCountDesc(final long id, final int pageNum, final int pageSize);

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
     * @implNote Potential threads must be created in the last week, be open and
     *           visible, have less than 3 answers and no answer marked as correct.
     * @return A random thread, if no thread matches the criteria, an empty optional
     */
    Optional<UserThread> getRandomThread();
}
