package ar.edu.itba.paw.persistence;

import java.util.List;
import java.util.Optional;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;

public interface UserAnswerDao {
    /**
     * Adds a new answer to the thread in the DB
     * 
     * @param user        The user that is answering.
     * @param thread      The thread to add the answer to.
     * @param answer      The answer body.
     * @param attachments The answer's attachments.
     * @return The newly created answer.
     * @throws InvalidEntryException If the user already replied to the thread.
     * @throws IllegalStateException If the generated key is not found.
     * @throws InvalidEntryException If an attachment doesn't exist.
     */
    UserAnswer create(final UserWithoutRoles user, final UserThread thread, final String answer,
            final List<Image> attachments);

    /**
     * Adds a new answer to another answer in the DB
     *
     * @param user        The user that is answering.
     * @param answer      The answer to reply to.
     * @param body        The answer body.
     * @param attachments The answer's attachments.
     * @return The newly created answer.
     * @throws InvalidEntryException If the user already replied to the thread.
     * @throws InvalidEntryException If the answer to reply to is non-existent or
     *                               the reply itself does not exist.
     * @throws IllegalStateException If the generated key is not found.
     * @throws InvalidEntryException If an attachment doesn't exist.
     */
    UserAnswer create(final UserWithoutRoles user, final UserAnswer answer, final String body,
            final List<Image> attachments);

    /**
     * Get the UserAnswer by id in the DB
     *
     * @param id The answer's id to search for.
     * @return The thread if found.
     */
    Optional<UserAnswer> findById(final long id);

    /**
     * Get the answers to a thread by the thread's id in the DB
     *
     * @deprecated Use the new sorted methods instead (for example,
     *             {@link #findByThreadIdPaginatedCreatedAtDesc(long, int, int)}).
     * @param threadId The thread to search answers from.
     * @param pageNum  Page number required.
     * @param pageSize Maximum page size.
     * @return The Paginated thread if found.
     */
    @Deprecated(forRemoval = true)
    Pagination<UserAnswer> findByThreadIdPaginated(final long threadId, final int pageNum, final int pageSize);

    /**
     * Provides an upvote to a user answer by both userId and AnswerId in the DB.
     *
     * @param userId   ID of the user that upvote the answer.
     * @param answerId ID of the answer that will be upvoted.
     * @throws InvalidEntryException If user has already voted the answer.
     */
    void upVote(final long userId, final long answerId);

    /**
     * Removes a vote from a user answer by both userId and AnswerId in the DB.
     *
     * @param userId   ID of the user that wants to remove their vote.
     * @param answerId ID of the answer that will have the vote removed.
     */
    void removeVote(final long userId, final long answerId);

    /**
     * Get the existence of a user's answer to a thread in the DB.
     *
     * @param threadId ID of the thread to check.
     * @param userId   ID of the user to check for.
     * @return True if the user has replied to the thread. False if the user hasn't.
     */
    boolean hasReplied(final long threadId, final long userId);

    /**
     * Get the existence of a user's vote to an answer in the DB.
     *
     * @param answerId ID of the answer to check.
     * @param userId   ID of the user to check for.
     * @return True if the user has voted. False if the user hasn't.
     */
    boolean hasVoted(final long answerId, final long userId);

    /**
     * Get the upvoted answers by a user in the DB.
     *
     * @deprecated Bugged method, use {@link #getUpvotedAnswersIds(long, long)}
     *             instead.
     * @param userId   ID of the user to check for.
     * @param threadId ID of the thread to check for.
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of reports per page.
     * @return A list of paginated upvoted answers.
     */
    @Deprecated(forRemoval = true)
    Pagination<UserAnswer> getUpvotedAnswersPaginated(final long userId, final long threadId, final int pageNum,
            final int pageSize);

    /**
     * Get the upvoted answers' ids by a user in the DB.
     *
     * @param userId   ID of the user to check for.
     * @param threadId ID of the thread to check for.
     * @return A list of all the upvoted answers' ids in the given thread.
     */
    List<Long> getUpvotedAnswersIds(final long userId, final long threadId);

    /**
     * Reports an answer in the DB.
     *
     * @param user           The user that is reporting the answer.
     * @param reportedAnswer The answer that is being reported.
     * @param reportReason   The reason for the report.
     * @return The newly created report.
     */
    UserAnswerReport reportUserAnswer(final UserWithoutRoles user, final UserAnswer reportedAnswer,
            final String reportReason);

    /**
     * Retrieves a page of answer reports in the DB.
     *
     * @deprecated Use the new filtered methods instead (for example,
     *             {@link #getOpenAnswerReportsPaginated(int, int)}).
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of reports per page.
     * @return A list of paginated answer reports.
     */
    @Deprecated(forRemoval = true)
    Pagination<UserAnswerReport> getAnswerReports(final long pageNum, final long pageSize);

    /**
     * Retrieves an answer report by its id in the DB.
     *
     * @param id The report's id to search for.
     * @return The report if found.
     */
    Optional<UserAnswerReport> getAnswerReportById(final long id);

    /**
     * Retrieves the reports of a user's answers by its id in the DB.
     * 
     * @param userId   The user's id to search for.
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of reports per page.
     * @return A list of paginated answers' reports.
     */
    Pagination<UserAnswerReport> getAnswerReportsToUserIdPaginated(final long userId, final int pageNum,
            final int pageSize);

    /**
     * Set the status of an answer report in the DB.
     * 
     * @param userAnswerReport The report to set the status for.
     * @param status           The status to set.
     */
    void setReportStatus(UserAnswerReport userAnswerReport, ReportStatus status);

    /**
     * Hide an answer in the DB.
     *
     * @param answerId ID of the answer to be hidden.
     * @throws InvalidEntryException If the thread is already hidden.
     */
    void hideAnswerById(final long answerId);

    /**
     * Unhide an answer in the DB.
     *
     * @param answerId ID of the answer to be unhidden.
     */
    void unhideAnswerById(final long answerId);

    /**
     * Get the answers to a thread by the thread's id in the DB, ordered by creation
     * date ascending.
     *
     * @param threadId The thread to search answers from.
     * @param pageNum  Page number required.
     * @param pageSize Maximum page size.
     * @return The Paginated thread if found.
     */
    Pagination<UserAnswer> findByThreadIdPaginatedCreatedAtAsc(final long threadId, final int pageNum,
            final int pageSize);

    /**
     * Get the answers to a thread by the thread's id in the DB, ordered by creation
     * date descending.
     *
     * @param threadId The thread to search answers from.
     * @param pageNum  Page number required.
     * @param pageSize Maximum page size.
     * @return The Paginated thread if found.
     */
    Pagination<UserAnswer> findByThreadIdPaginatedCreatedAtDesc(final long threadId, final int pageNum,
            final int pageSize);

    /**
     * Get the answers to a thread by the thread's id in the DB, ordered by vote
     * count ascending.
     *
     * @param threadId The thread to search answers from.
     * @param pageNum  Page number required.
     * @param pageSize Maximum page size.
     * @return The Paginated thread if found.
     */
    Pagination<UserAnswer> findByThreadIdPaginatedVotesAsc(final long threadId, final int pageNum, final int pageSize);

    /**
     * Get the answers to a thread by the thread's id in the DB, ordered by vote
     * count descending.
     *
     * @param threadId The thread to search answers from.
     * @param pageNum  Page number required.
     * @param pageSize Maximum page size.
     * @return The Paginated thread if found.
     */
    Pagination<UserAnswer> findByThreadIdPaginatedVotesDesc(final long threadId, final int pageNum, final int pageSize);

    /**
     * Get the answers to an answer by the answer's id in the DB
     *
     * @param answerId ID of the answer for which all answers will be picked up
     * @param pageNum  Page number required.
     * @param pageSize Maximum page size.
     * @return The Paginated answers to the answer if found.
     */
    Pagination<UserAnswer> findByAnswerIdPaginated(final long answerId, final int pageNum, final int pageSize);

    /**
     * Retrieve all the open answer reports in the DB.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of answers per page.
     * @return A list of paginated answer reports
     */
    Pagination<UserAnswerReport> getOpenAnswerReportsPaginated(final long pageNum, final long pageSize);

    /**
     * Retrieve all the approved answer reports in the DB.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of answers per page.
     * @return A list of paginated answer reports
     */
    Pagination<UserAnswerReport> getApprovedAnswerReportsPaginated(final long pageNum, final long pageSize);

    /**
     * Retrieve all the rejected answer reports in the DB.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of answers per page.
     * @return A list of paginated answer reports
     */
    Pagination<UserAnswerReport> getRejectedAnswerReportsPaginated(final long pageNum, final long pageSize);

    /**
     * Retrieve all the answer reports in the DB.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of answers per page.
     * @return A list of paginated answer reports
     */
    Pagination<UserAnswerReport> getAllAnswerReportsPaginated(final long pageNum, final long pageSize);
}
