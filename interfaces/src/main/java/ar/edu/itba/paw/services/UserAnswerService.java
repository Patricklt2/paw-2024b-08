package ar.edu.itba.paw.services;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.exceptions.NotFoundException;
import ar.edu.itba.paw.models.exceptions.UserAlreadyVotedException;

import java.util.List;

public interface UserAnswerService {
    /**
     * Adds a new answer to the thread in the service
     * 
     * @param user        The user that is answering.
     * @param thread      The thread to add the answer to.
     * @param answer      The answer body.
     * @param attachments The answer's attachments.
     * @return The newly created answer.
     * @throws IllegalArgumentException If the answer is empty.
     * @throws NotFoundException        If the user or thread is not found.
     * @throws IllegalStateException    If a DB layer exception happens
     *                                  ({@see UserAnswerDao})
     */
    UserAnswer create(final User user, final UserThread thread, final String answer, final List<byte[]> attachments);

    /**
     * Adds a new answer to another answer in the service
     *
     * @param user        The user that is answering.
     * @param answer      The answer to reply to.
     * @param body        The answer body.
     * @param attachments The answer's attachments.
     * @return The newly created answer.
     * @throws IllegalArgumentException If the answer is empty.
     * @throws NotFoundException        If the user or answer is not found.
     * @throws IllegalStateException    If a DB layer exception happens
     *                                  ({@see UserAnswerDao})
     */
    UserAnswer create(final User user, final UserAnswer answer, final String body, final List<byte[]> attachments);

    /**
     * Adds a new answer to a thread, resolving the (visible) thread by id.
     *
     * @param user        The user that is answering.
     * @param threadId    The id of the thread to reply to.
     * @param body        The answer body.
     * @param attachments The answer's attachments.
     * @return The newly created answer.
     * @throws NotFoundException If the thread doesn't exist or is hidden.
     */
    UserAnswer createReplyToThread(final User user, final long threadId, final String body,
            final List<byte[]> attachments);

    /**
     * Adds a new answer to another answer, resolving the (visible) answer by id.
     *
     * @param user        The user that is answering.
     * @param answerId    The id of the answer to reply to.
     * @param body        The answer body.
     * @param attachments The answer's attachments.
     * @return The newly created answer.
     * @throws NotFoundException If the answer doesn't exist or is hidden.
     */
    UserAnswer createReplyToAnswer(final User user, final long answerId, final String body,
            final List<byte[]> attachments);

    /**
     * Get the UserAnswer by id in the service
     *
     * @param id The answer's id to search for.
     * @return The thread if found.
     */
    UserAnswer findById(final long id);

    /**
     * Get a UserAnswer by id in the service, or fail.
     *
     * @param id The answer's id to search for.
     * @return The answer if found.
     * @throws NotFoundException If the answer doesn't exist.
     */
    UserAnswer getById(final long id);

    /**
     * Get a visible UserAnswer by id in the service, or fail.
     *
     * @param id The answer's id to search for.
     * @return The answer if found and visible.
     * @throws NotFoundException If the answer doesn't exist or is hidden.
     */
    UserAnswer getVisibleById(final long id);

    /**
     * Upvote an answer in the service.
     *
     * @param user   User that upvote the answer.
     * @param answer Answer that will be upvoted.
     * @throws UserAlreadyVotedException If user has already voted the answer.
     */
    void upVote(final User user, final UserAnswer answer);

    /**
     * Removes a vote from a user answer in the service.
     *
     * @param user   User that wants to remove their vote.
     * @param answer Answer that will have the vote removed.
     */
    void removeVote(final User user, final UserAnswer answer);

    /**
     * Set whether a user has upvoted an answer in the service. No-op if the user is
     * already in the target state.
     *
     * @param user     User whose vote is being set.
     * @param answer   Answer to set the vote on.
     * @param upvoted  Whether the user should have the answer upvoted.
     */
    void setUpvoted(final User user, final UserAnswer answer, final boolean upvoted);

    /**
     * Get the existence of a user's answer to a thread exists in the Service.
     *
     * @param thread The thread to check.
     * @param user   The user to check for.
     * @return True if the user has replied to the thread. False if the user hasn't.
     */
    boolean hasReplied(final UserThread thread, final User user);

    /**
     * Get the existence of a user's vote to an answer in the Service.
     *
     * @param answer The answer to check.
     * @param user   The user to check for.
     * @return True if the user has voted. False if the user hasn't.
     */
    boolean hasVoted(final UserAnswer answer, final User user);

    /**
     * Get a list of all upvoted answers' ids by a user in a specific thread.
     *
     * @param user   The user to check for.
     * @param thread The thread to check.
     * @return A list of all the upvoted answers' ids in the given thread.
     */
    List<Long> getUpvotedAnswersIds(final User user, final UserThread thread);

    /**
     * Hide an answer in the service.
     *
     * @param answer The answer to be hidden.
     * @throws TBD If the answer is already hidden.
     */
    void hideAnswer(final UserAnswer answer);

    /**
     * Unhide an answer in the service.
     *
     * @param answer The answer to be unhidden.
     * @throws NotFoundException If the answer is already unhidden.
     */
    void unhideAnswer(final UserAnswer answer);

    /**
     * Get the answers to a thread by a thread in the Service, in the given order.
     *
     * @param thread The thread to search answers from.
     * @param start  The first index to retrieve.
     * @param limit  The upper limit of answers to retrieve.
     * @param order  The ordering key ({@code newer}, {@code older},
     *               {@code least_votes}; defaults to most votes).
     * @return The Paginated thread if found.
     */
    Pagination<UserAnswer> findByThreadPaginated(final UserThread thread, final int start, final int limit,
            final String order);

    /**
     * Get the answers to a thread in the Service, resolving the (visible) thread by
     * id, in the given order.
     *
     * @param threadId The id of the thread to search answers from.
     * @param start    The first index to retrieve.
     * @param limit    The upper limit of answers to retrieve.
     * @param order    The ordering key (see {@link #findByThreadPaginated}).
     * @return The paginated answers.
     * @throws NotFoundException If the thread doesn't exist or is hidden.
     */
    Pagination<UserAnswer> findByThreadIdPaginated(final long threadId, final int start, final int limit,
            final String order);

    /**
     * List the replies for exactly one of a thread or an answer, resolving the
     * (visible) target by id. Exactly one of {@code threadId} / {@code answerId}
     * must be non-zero.
     *
     * @param threadId The thread id to list answers for, or {@code 0}.
     * @param answerId The answer id to list replies for, or {@code 0}.
     * @param start    The first index to retrieve.
     * @param limit    The upper limit of answers to retrieve.
     * @param order    The ordering key (applies to thread replies; see
     *                 {@link #findByThreadPaginated}).
     * @return The paginated replies.
     * @throws IllegalArgumentException If both ids are set or both are missing.
     * @throws NotFoundException        If the target thread/answer doesn't exist or
     *                                  is hidden.
     */
    Pagination<UserAnswer> listReplies(final long threadId, final long answerId, final int start, final int limit,
            final String order);

    /**
     * Get the answers to a thread by a thread in the Service, ordered by
     * creation date ascending.
     *
     * @param thread The thread to search answers from.
     * @param start  The first index to retrieve.
     * @param limit  The upper limit of answers to retrieve.
     * @return The Paginated thread if found.
     */
    Pagination<UserAnswer> findByThreadPaginatedCreatedAtAsc(final UserThread thread, final int start,
            final int limit);

    /**
     * Get the answers to a thread by a thread in the Service, ordered by
     * creation date descending.
     *
     * @param thread The thread to search answers from.
     * @param start  The first index to retrieve.
     * @param limit  The upper limit of answers to retrieve.
     * @return The Paginated thread if found.
     */
    Pagination<UserAnswer> findByThreadPaginatedCreatedAtDesc(final UserThread thread, final int start,
            final int limit);

    /**
     * Get the answers to a thread by a thread in the Service, ordered by
     * vote count ascending.
     *
     * @param thread The thread to search answers from.
     * @param start  The first index to retrieve.
     * @param limit  The upper limit of answers to retrieve.
     * @return The Paginated thread if found.
     */
    Pagination<UserAnswer> findByThreadPaginatedVotesAsc(final UserThread thread, final int start,
            final int limit);

    /**
     * Get the answers to a thread by a thread in the Service, ordered by
     * vote count descending.
     *
     * @param thread The thread to search answers from.
     * @param start  The first index to retrieve.
     * @param limit  The upper limit of answers to retrieve.
     * @return The Paginated thread if found.
     */
    Pagination<UserAnswer> findByThreadPaginatedVotesDesc(final UserThread thread, final int start,
            final int limit);

    /**
     * Get the answers to an answer in the Service
     *
     * @param answer Answer for which all answers will be picked up
     * @param start  The first index to retrieve.
     * @param limit  The upper limit of answers to retrieve.
     * @return The Paginated answers to the answer if found.
     */
    Pagination<UserAnswer> findByAnswerPaginated(final UserAnswer answer, final int start, final int limit);
}
