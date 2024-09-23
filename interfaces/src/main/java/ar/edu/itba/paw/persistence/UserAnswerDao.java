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
     * Get the UserAnswer by id in the DB
     *
     * @param id The answer's id to search for.
     * @return The thread if found.
     */
    Optional<UserAnswer> findById(final long id);

    /**
     * Get the answers to a thread by the thread's id in the DB
     *
     * @param threadId The thread to search answers from.
     * @param pageNum  Page number required.
     * @param pageSize Maximum page size.
     * @return The Paginated thread if found.
     */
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
     *
     * @param userId
     * @param threadId
     * @param pageNum
     * @param pageSize
     * @return
     */
    Pagination<UserAnswer> getUpvotedAnswersPaginated(final long userId, final long threadId, final int pageNum, final int pageSize);

    /**
     *
     */
    UserAnswerReport reportUserAnswer(final UserWithoutRoles user, final UserAnswer reportedAnswer, final String reportReason);

    /**
     *
     */
    Pagination<UserAnswerReport> getAnswerReports(final long pageNum, final long pageSize);

    /**
     *
     */
    Optional<UserAnswerReport> getAnswerReportById(final long id);

    /**
     *
     * @param userId
     * @param pageNum
     * @param pageSize
     * @return
     */
    Pagination<UserAnswerReport> getAnswerReportsToUserIdPaginated(final long userId, final int pageNum, final int pageSize);

    /**
     *
     * @param userAnswerReport
     * @param status
     */
    void setReportStatus(UserAnswerReport userAnswerReport, ReportStatus status);
}
