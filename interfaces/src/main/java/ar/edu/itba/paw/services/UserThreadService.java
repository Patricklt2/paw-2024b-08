package ar.edu.itba.paw.services;

import java.util.List;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.exceptions.InvalidAttachmentTypeException;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;
import ar.edu.itba.paw.models.exceptions.NotFoundException;

public interface UserThreadService {
    /**
     * Creates a new UserThread in the service
     *
     * @implNote If a tag doesn't exist, it's quietly ignored.
     * @param user        The user that is creating the thread.
     * @param title       The thread's title.
     * @param body        The thread's body.
     * @param tags        The thread's tags.
     * @param attachments The thread's attachments.
     * @throws IllegalArgumentException       If a tag doesn't exist.
     * @throws InvalidAttachmentTypeException If an attachment isn't an image.
     * @throws IllegalStateException          If a DB layer exception happens
     *                                        ({@see UserThreadDao})
     * @throws NotFoundException              If the user, tag or image doesn't
     *                                        exist in the DB (most probably User).
     * @return The newly created thread.
     */
    UserThread create(final User user, final String title, final String body, final List<String> tags,
            final List<byte[]> attachments, final String community);

    /**
     * Get the UserThread by id in the service
     *
     * @param id The thread's id to search for.
     * @return The thread if found.
     */
    UserThread findById(final long id);

    /**
     * Search the threads by text in the service.
     *
     * @param requireAllTerms Indicates whether search will be inclusive or
     *                        exclusive.
     * @param queryText       The text for which hits will be searched for.
     * @return A list of UserThreads.
     */
    List<UserThread> searchByText(final String queryText, final boolean requireAllTerms);

    /**
     * Deletes a thread in the service.
     *
     * @param thread The thread to be deleted.
     */
    void deleteThread(final UserThread thread);

    /**
     * Closes a thread in the service.
     *
     * @param thread The thread to be closed.
     * @throws TBD If the thread is already closed.
     */
    void closeThread(final UserThread thread);

    /**
     * Open a thread in the service.
     *
     * @param thread The thread to be opened.
     * @throws NotFoundException If the thread is already closed.
     */
    void openThread(final UserThread thread);

    /**
     * Hide a thread in the service.
     *
     * @param thread The thread to be hidden.
     * @throws InvalidEntryException If the thread is already hidden.
     */
    void hideThread(final UserThread thread);

    /**
     * Unhides a thread in the service.
     *
     * @param thread The thread to be unhidden.
     */
    void unhideThread(final UserThread thread);

    /**
     * Marks the answer as correct in the service
     *
     * @param thread The thread that the answer belongs to.
     * @param answer The answer to mark as correct.
     * @throws IllegalArgumentException If the answer doesn't belong to the thread.
     */
    void markCorrect(final UserThread thread, final UserAnswer answer);

    /**
     * Reports a thread in the service.
     *
     * @param user           The user that is reporting the thread.
     * @param reportedThread The thread that is being reported.
     * @param reportReason   The reason for the report.
     * @return The newly created report.
     */
    UserThreadReport reportUserThread(final User user, final UserThread reportedThread, final String reportReason);

    /**
     * Get a thread report by its id in the service.
     * 
     * @param reportId The report's id to search for.
     * @return The report if found.
     */
    UserThreadReport getThreadReportById(final long reportId);

    /**
     * Get all the user's thread with reports in the service.
     *
     * @param user   The user to search for.
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of reports per page.
     * @return
     */
    Pagination<UserThreadReport> getThreadReportsToUserPaginated(final User user, final int pageNum,
            final int pageSize);

    /**
     * Set the status of a thread report in the service.
     *
     * @param userThreadReport The report to set the status for.
     * @param status           The status to set.
     */
    void setReportStatus(UserThreadReport userThreadReport, ReportStatus status);

    /**
     * Retrieves a page of threads in the Service, ordered by creation date
     * ascending.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated threads in the specified page.
     */
    Pagination<UserThread> getPaginatedCreatedAtAsc(final int pageNum, final int pageSize);

    /**
     * Retrieves a page of threads in the Service, ordered by creation date
     * descending.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated threads in the specified page.
     */
    Pagination<UserThread> getPaginatedCreatedAtDesc(final int pageNum, final int pageSize);

    /**
     * Retrieves a page of threads in the Service, ordered by answer amount
     * ascending.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated threads in the specified page.
     */
    Pagination<UserThread> getPaginatedAnswerCountAsc(final int pageNum, final int pageSize);

    /**
     * Retrieves a page of threads in the Service, ordered by answer amount
     * descending.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated threads in the specified page.
     */
    Pagination<UserThread> getPaginatedAnswerCountDesc(final int pageNum, final int pageSize);

    /**
     * Retrieves a page of threads in the Service, ordered by correct answer
     * ascending.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated threads in the specified page.
     */
    Pagination<UserThread> getPaginatedHasSolutionAsc(final int pageNum, final int pageSize);

    /**
     * Retrieves a page of threads in the Service, ordered by correct answer
     * descending.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated threads in the specified page.
     */
    Pagination<UserThread> getPaginatedHasSolutionDesc(final int pageNum, final int pageSize);

    /**
     * Retrieves a page of community threads in the Service, ordered by creation date ascending.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @param community The community to search for.
     * @return A list of paginated threads in the specified page.
     */
    Pagination<UserThread> getByCommunityPaginatedCreatedAtAsc(final int pageNum, final int pageSize,
                                                               Community community);


    /**
     * Retrieves a page of community threads in the Service, ordered by creation date descending.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @param community The community to search for.
     * @return A list of paginated threads in the specified page.
     */
    Pagination<UserThread> getByCommunityPaginatedCreatedAtDesc(final int pageNum, final int pageSize,
                                                                Community community);

    /**
     * Retrieves a page of community threads in the Service, ordered by answer amount ascending.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @param community The community to search for.
     * @return A list of paginated threads in the specified page.
     */
    Pagination<UserThread> getByCommunityPaginatedAnswerCountAsc(final int pageNum, final int pageSize,
                                                                 Community community);

    /**
     * Retrieves a page of community threads in the Service, ordered by answer amount descending.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @param community The community to search for.
     * @return A list of paginated threads in the specified page.
     */
    Pagination<UserThread> getByCommunityPaginatedAnswerCountDesc(final int pageNum, final int pageSize,
                                                                  Community community);

    /**
     * Retrieves a page of community threads in the Service, ordered by correct answer ascending.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @param community The community to search for.
     * @return A list of paginated threads in the specified page.
     */
    Pagination<UserThread> getByCommunityPaginatedHasSolutionAsc(final int pageNum, final int pageSize,
                                                                 Community community);

    /**
     * Retrieves a page of community threads in the Service, ordered by correct answer descending.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @param community The community to search for.
     * @return A list of paginated threads in the specified page.
     */
    Pagination<UserThread> getByCommunityPaginatedHasSolutionDesc(final int pageNum, final int pageSize,
                                                                  Community community);

    /**
     * Retrieve the threads by a user in the service, ordered by creation date
     * ascending.
     *
     * @param user     The user to search for.
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated threads that the user has created.
     */
    Pagination<UserThread> findByUserPaginatedCreatedAtAsc(final User user, final int pageNum, final int pageSize);

    /**
     * Retrieve the threads by a user in the service, ordered by creation date
     * descending.
     *
     * @param user     The user to search for.
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated threads that the user has created.
     */
    Pagination<UserThread> findByUserPaginatedCreatedAtDesc(final User user, final int pageNum, final int pageSize);

    /**
     * Retrieve the threads by a user in the service, ordered by answer count
     * ascending.
     *
     * @param user     The user to search for.
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated threads that the user has created.
     */
    Pagination<UserThread> findByUserPaginatedAnswerCountAsc(final User user, final int pageNum, final int pageSize);

    /**
     * Retrieve the threads by a user in the service, ordered by answer count
     * descending.
     *
     * @param user     The user to search for.
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated threads that the user has created.
     */
    Pagination<UserThread> findByUserPaginatedAnswerCountDesc(final User user, final int pageNum, final int pageSize);

    /**
     * Retrieve the threads by a user in the service, ordered by correct answer
     * ascending.
     *
     * @param user     The user to search for.
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated threads that the user has created.
     */
    Pagination<UserThread> findByUserPaginatedHasSolutionAsc(final User user, final int pageNum, final int pageSize);

    /**
     * Retrieve the threads by a user in the service, ordered by correct answer
     * descending.
     *
     * @param user     The user to search for.
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated threads that the user has created.
     */
    Pagination<UserThread> findByUserPaginatedHasSolutionDesc(final User user, final int pageNum, final int pageSize);

    /**
     * Retrieves the threads that have all the specified tags in the service,
     * ordered by creation date ascending
     *
     * @param tags     The tags to search for.
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated threads that have the specified tags.
     * @throws IllegalArgumentException If the tags list is empty.
     */
    Pagination<UserThread> findByTagsPaginatedCreatedAtAsc(final List<Tag> tags, final int pageNum, final int pageSize);

    /**
     * Retrieves the threads that have all the specified tags in the service,
     * ordered by creation date descending
     *
     * @param tags     The tags to search for.
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated threads that have the specified tags.
     * @throws IllegalArgumentException If the tags list is empty.
     */
    Pagination<UserThread> findByTagsPaginatedCreatedAtDesc(final List<Tag> tags, final int pageNum,
            final int pageSize);

    /**
     * Retrieves the threads that have all the specified tags in the service,
     * ordered by answer amount ascending
     *
     * @param tags     The tags to search for.
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated threads that have the specified tags.
     * @throws IllegalArgumentException If the tags list is empty.
     */
    Pagination<UserThread> findByTagsPaginatedAnswerCountAsc(final List<Tag> tags, final int pageNum,
            final int pageSize);

    /**
     * Retrieves the threads that have all the specified tags in the service,
     * ordered by answer amount descending
     *
     * @param tags     The tags to search for.
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated threads that have the specified tags.
     * @throws IllegalArgumentException If the tags list is empty.
     */
    Pagination<UserThread> findByTagsPaginatedAnswerCountDesc(final List<Tag> tags, final int pageNum,
            final int pageSize);

    /**
     * Retrieves the threads that have all the specified tags in the service,
     * ordered by correct answer ascending
     *
     * @param tags     The tags to search for.
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated threads that have the specified tags.
     * @throws IllegalArgumentException If the tags list is empty.
     */
    Pagination<UserThread> findByTagsPaginatedHasSolutionAsc(final List<Tag> tags, final int pageNum, final int pageSize);

    /**
     * Retrieves the threads that have all the specified tags in the service,
     * ordered by correct answer descending
     *
     * @param tags     The tags to search for.
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated threads that have the specified tags.
     * @throws IllegalArgumentException If the tags list is empty.
     */
    Pagination<UserThread> findByTagsPaginatedHasSolutionDesc(final List<Tag> tags, final int pageNum, final int pageSize);

    /**
     * Retrieve all the open thread reports in the Service.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated thread reports
     */
    Pagination<UserThreadReport> getOpenThreadReportsPaginated(final int pageNum, final int pageSize);

    /**
     * Retrieve all the approved thread reports in the Service.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated thread reports
     */
    Pagination<UserThreadReport> getApprovedThreadReportsPaginated(final int pageNum, final int pageSize);

    /**
     * Retrieve all the rejected thread reports in the Service.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated thread reports
     */
    Pagination<UserThreadReport> getRejectedThreadReportsPaginated(final int pageNum, final int pageSize);

    /**
     * Retrieve all the thread reports in the Service.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated thread reports
     */
    Pagination<UserThreadReport> getAllThreadReportsPaginated(final int pageNum, final int pageSize);

    /**
     * Retrieve a random thread with potential to new answers in the service.
     * 
     * @implNote Potential threads must be created in the last week, be open and
     *           visible, have less than 3 answers and no answer marked as correct.
     * @return A random thread, if no thread matches the criteria, an empty optional
     */
    UserThread getRandomThread();
}
