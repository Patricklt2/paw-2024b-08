package ar.edu.itba.paw.persistence;

import java.util.List;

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
     * @throws InvalidEntryException If the user or the thread doesn't exist.
     * @throws IllegalStateException If the generated key is not found.
     * @throws InvalidEntryException If an attachment doesn't exist.
     */
    UserAnswer create(final User user, final UserThread thread, final String answer, final List<Image> attachments);

    /**
     * Adds a new answer to another answer in the DB
     *
     * @param user        The user that is answering.
     * @param answer      The answer to reply to.
     * @param body        The answer body.
     * @param attachments The answer's attachments.
     * @return The newly created answer.
     * @throws InvalidEntryException If the user or the answer doesn't exist.
     * @throws InvalidEntryException If the answer to reply to is non-existent or
     *                               the reply itself does not exist.
     * @throws IllegalStateException If the generated key is not found.
     * @throws InvalidEntryException If an attachment doesn't exist.
     */
    UserAnswer create(final User user, final UserAnswer answer, final String body, final List<Image> attachments);

    /**
     * Get the UserAnswer by id in the DB
     *
     * @param id The answer's id to search for.
     * @return The thread if found.
     */
    UserAnswer find(final long id);

    /**
     * Provides an upvote to a user answer in the DB.
     *
     * @param user   The user that upvote the answer.
     * @param answer The answer that will be upvoted.
     */
    void upvote(final User user, final UserAnswer answer);

    /**
     * Removes a vote from a user answer in the DB.
     *
     * @param user   The user that wants to remove their vote.
     * @param answer The answer that will have the vote removed.
     */
    void removeVote(final User user, final UserAnswer answer);

    /**
     * Get the existence of a user's answer to a thread in the DB.
     *
     * @param thread The thread to check.
     * @param user   The user to check for.
     * @return True if the user has replied to the thread. False if the user hasn't.
     */
    boolean hasReplied(final User user, final UserThread thread);

    /**
     * Get the existence of a user's vote to an answer in the DB.
     *
     * @param answer The answer to check.
     * @param user   The user to check for.
     * @return True if the user has voted. False if the user hasn't.
     */
    boolean hasVoted(final User user, final UserAnswer answer);

    /**
     * Get the upvoted answers' ids by a user in the DB.
     *
     * @param user   The user to check for.
     * @param thread The thread to check for.
     * @return A list of all the upvoted answers' ids in the given thread.
     */
    List<Long> getUpvotedAnswersIds(final User user, final UserThread thread);

    /**
     * Hide an answer in the DB.
     *
     * @param answer The answer to be hidden.
     * @throws InvalidEntryException If the thread is already hidden.
     */
    void hideAnswer(final UserAnswer answer);

    /**
     * Unhide an answer in the DB.
     *
     * @param answer The answer to be unhidden.
     */
    void unhideAnswer(final UserAnswer answer);

    /**
     * Get the answers to a thread in the DB, ordered by creation date ascending.
     *
     * @param thread The thread to search answers from.
     * @param start  The first index to retrieve.
     * @param limit  The upper limit of answers to retrieve.
     * @return The Paginated thread if found.
     */
    Pagination<UserAnswer> findByThreadPaginatedCreatedAtAsc(final UserThread thread, final int start,
            final int limit);

    /**
     * Get the answers to a thread in the DB, ordered by creation date descending.
     *
     * @param thread The thread to search answers from.
     * @param start  The first index to retrieve.
     * @param limit  The upper limit of answers to retrieve.
     * @return The Paginated thread's answers if found.
     */
    Pagination<UserAnswer> findByThreadPaginatedCreatedAtDesc(final UserThread thread, final int start,
            final int limit);

    /**
     * Get the answers to a thread in the DB, ordered by vote count ascending.
     *
     * @param thread The thread to search answers from.
     * @param start  The first index to retrieve.
     * @param limit  The upper limit of answers to retrieve.
     * @return The Paginated thread's answers if found.
     */
    Pagination<UserAnswer> findByThreadPaginatedVotesAsc(final UserThread thread, final int start,
            final int limit);

    /**
     * Get the answers to a thread in the DB, ordered by vote count descending.
     *
     * @param thread The thread to search answers from.
     * @param start  The first index to retrieve.
     * @param limit  The upper limit of answers to retrieve.
     * @return The Paginated thread's answers if found.
     */
    Pagination<UserAnswer> findByThreadPaginatedVotesDesc(final UserThread thread, final int start,
            final int limit);

    /**
     * Get the answers to an answer in the DB.
     *
     * @param answer The answer for which all answers will be picked up
     * @param start  The first index to retrieve.
     * @param limit  The upper limit of answers to retrieve.
     * @return The Paginated answers to the answer if found.
     */
    Pagination<UserAnswer> findByAnswerPaginated(final UserAnswer answer, final int start, final int limit);
}
