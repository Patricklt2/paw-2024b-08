package ar.edu.itba.paw.services;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;
import ar.edu.itba.paw.models.exceptions.UserAlreadyRepliedException;
import ar.edu.itba.paw.models.exceptions.UserAlreadyVotedException;

import java.util.List;
import java.util.Optional;

public interface UserAnswerService {
    /**
     * Adds a new answer to the thread in the service
     * 
     * @param user        The user that is answering.
     * @param thread      The thread to add the answer to.
     * @param answer      The answer body.
     * @param attachments The answer's attachments.
     * @return The newly created answer.
     * @throws IllegalArgumentException    If the answer is empty.
     * @throws IllegalStateException       If a DB layer exception happens
     *                                     ({@see UserAnswerDao})
     * @throws UserAlreadyRepliedException If the user already replied to the
     *                                     thread.
     */
    UserAnswer create(final UserWithoutRoles user, final UserThread thread, final String answer,
            final List<byte[]> attachments);

    /**
     * Adds a new answer to another answer in the service
     *
     * @param user        The user that is answering.
     * @param answer      The answer to reply to.
     * @param body        The answer body.
     * @param attachments The answer's attachments.
     * @return The newly created answer.
     * @throws IllegalArgumentException If the answer is empty.
     * @throws IllegalStateException    If a DB layer exception happens
     *                                  ({@see UserAnswerDao})
     */
    UserAnswer create(final UserWithoutRoles user, final UserAnswer answer, final String body,
            final List<byte[]> attachments);

    /**
     * Get the UserAnswer by id in the service
     *
     * @param id The answer's id to search for.
     * @return The thread if found.
     */
    Optional<UserAnswer> findById(final long id);

    /**
     * Get the answers to a thread by the thread's id in the service.
     *
     * @deprecated Use the new sorted methods instead (for example,
     *             {@link #findByThreadIdPaginatedCreatedAtDesc(UserThread, int, int)}).
     * @param thread   The thread to search answers from.
     * @param pageNum  Page number required.
     * @param pageSize Maximum page size.
     * @return The Paginated thread if found.
     * @throws IllegalArgumentException If the page or pageSize are less than 1.
     */
    @Deprecated(forRemoval = true)
    Pagination<UserAnswer> findByThreadPaginated(final UserThread thread, final int pageNum, final int pageSize);

    /**
     * Upvote an answer in the service.
     *
     * @param user   User that upvote the answer.
     * @param answer Answer that will be upvoted.
     * @throws UserAlreadyVotedException If user has already voted the answer.
     */
    void upVote(final UserWithoutRoles user, final UserAnswer answer);

    /**
     * Removes a vote from a user answer in the service.
     *
     * @param user   User that wants to remove their vote.
     * @param answer Answer that will have the vote removed.
     */
    void removeVote(final UserWithoutRoles user, final UserAnswer answer);

    /**
     * Get the existence of a user's answer to a thread exists in the Service.
     *
     * @param thread The thread to check.
     * @param user   The user to check for.
     * @return True if the user has replied to the thread. False if the user hasn't.
     */
    boolean hasReplied(final UserThread thread, final UserWithoutRoles user);

    /**
     * Get the existence of a user's vote to an answer in the Service.
     *
     * @param answer The answer to check.
     * @param user   The user to check for.
     * @return True if the user has voted. False if the user hasn't.
     */
    boolean hasVoted(final UserAnswer answer, final UserWithoutRoles user);

    /**
     * Get a list of all upvoted answers by a user in a specific thread.
     *
     * @deprecated Bugged method, use
     *             {@link #getUpvotedAnswersIds(UserWithoutRoles, UserThread)}
     *             instead.
     * @param user   The user to check for.
     * @param thread The thread to check.
     * @return A list of all upvoted answers in the given thread
     */
    @Deprecated(forRemoval = true)
    Pagination<UserAnswer> getUpvotedAnswersPaginated(final UserWithoutRoles user, UserThread thread, final int pageNum,
            final int pageSize);

    /**
     * Get a list of all upvoted answers' ids by a user in a specific thread.
     *
     * @param user   The user to check for.
     * @param thread The thread to check.
     * @return A list of all the upvoted answers' ids in the given thread.
     */
    List<Long> getUpvotedAnswersIds(final UserWithoutRoles user, final UserThread thread);

    /**
     * Adds a new report to the answer in the service.
     *
     * @param user           The user that is reporting.
     * @param reportedAnswer The answer to report.
     * @param reportReason   The reason for the report.
     * @return The newly created report.
     */
    UserAnswerReport reportUserAnswer(final UserWithoutRoles user, final UserAnswer reportedAnswer,
            final String reportReason);

    /**
     * Get all the answers' reports in the service.
     *
     * @deprecated Use the new filtered methods instead (for example,
     *             {@link #getOpenAnswerReportsPaginated(int, int)}).
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of reports per page.
     * @return A list of paginated answers' reports.
     */
    @Deprecated(forRemoval = true)
    Pagination<UserAnswerReport> getAnswerReports(final long pageNum, final long pageSize);

    /**
     * Get an answer report by id in the service.
     *
     * @param id The answer report's id to search for.
     * @return The answer report if found.
     */
    Optional<UserAnswerReport> getAnswerReportById(final long id);

    /**
     * Get all the answers' reports to a user in the service.
     *
     * @param userId   The user's id to search for.
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of reports per page.
     * @return A list of paginated answers' reports.
     */
    Pagination<UserAnswerReport> getAnswerReportsToUserIdPaginated(final long userId, final int pageNum,
            final int pageSize);

    /**
     * Set the status of an answer report in the service.
     *
     * @param userAnswerReport The report to set the status for.
     * @param status           The status to set.
     */
    void setReportStatus(UserAnswerReport userAnswerReport, ReportStatus status);

    /**
     * Hide an answer in the service.
     *
     * @param answerId ID of the answer to be hidden.
     * @throws InvalidEntryException If the thread is already hidden.
     */
    void hideAnswerById(final long answerId);

    /**
     * Unhide an answer in the service.
     *
     * @param answerId ID of the answer to be unhidden.
     */
    void unhideAnswerById(final long answerId);

    /**
     * Get the answers to a thread by the thread's id in the Service, ordered by
     * creation date ascending.
     *
     * @param thread   The thread to search answers from.
     * @param pageNum  Page number required.
     * @param pageSize Maximum page size.
     * @return The Paginated thread if found.
     */
    Pagination<UserAnswer> findByThreadIdPaginatedCreatedAtAsc(final UserThread thread, final int pageNum,
            final int pageSize);

    /**
     * Get the answers to a thread by the thread's id in the Service, ordered by
     * creation date descending.
     *
     * @param thread   The thread to search answers from.
     * @param pageNum  Page number required.
     * @param pageSize Maximum page size.
     * @return The Paginated thread if found.
     */
    Pagination<UserAnswer> findByThreadIdPaginatedCreatedAtDesc(final UserThread thread, final int pageNum,
            final int pageSize);

    /**
     * Get the answers to a thread by the thread's id in the Service, ordered by
     * vote count ascending.
     *
     * @param thread   The thread to search answers from.
     * @param pageNum  Page number required.
     * @param pageSize Maximum page size.
     * @return The Paginated thread if found.
     */
    Pagination<UserAnswer> findByThreadIdPaginatedVotesAsc(final UserThread thread, final int pageNum,
            final int pageSize);

    /**
     * Get the answers to a thread by the thread's id in the Service, ordered by
     * vote count descending.
     *
     * @param thread   The thread to search answers from.
     * @param pageNum  Page number required.
     * @param pageSize Maximum page size.
     * @return The Paginated thread if found.
     */
    Pagination<UserAnswer> findByThreadIdPaginatedVotesDesc(final UserThread thread, final int pageNum,
            final int pageSize);

    /**
     * Get the answers to an answer in the Service
     *
     * @param answer   Answer for which all answers will be picked up
     * @param pageNum  Page number required.
     * @param pageSize Maximum page size.
     * @return The Paginated answers to the answer if found.
     */
    Pagination<UserAnswer> findByAnswerIdPaginated(final UserAnswer answer, final int pageNum, final int pageSize);

    /**
     * Retrieve all the open answer reports in the Service.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of answers per page.
     * @return A list of paginated answer reports
     */
    Pagination<UserAnswerReport> getOpenAnswerReportsPaginated(final long pageNum, final long pageSize);

    /**
     * Retrieve all the approved answer reports in the Service.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of answers per page.
     * @return A list of paginated answer reports
     */
    Pagination<UserAnswerReport> getApprovedAnswerReportsPaginated(final long pageNum, final long pageSize);

    /**
     * Retrieve all the rejected answer reports in the Service.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of answers per page.
     * @return A list of paginated answer reports
     */
    Pagination<UserAnswerReport> getRejectedAnswerReportsPaginated(final long pageNum, final long pageSize);

    /**
     * Retrieve all the answer reports in the Service.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of answers per page.
     * @return A list of paginated answer reports
     */
    Pagination<UserAnswerReport> getAllAnswerReportsPaginated(final long pageNum, final long pageSize);
}
