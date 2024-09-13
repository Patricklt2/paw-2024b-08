package ar.edu.itba.paw.services;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.exceptions.UserAlreadyRepliedException;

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
     * Get the UserAnswer by id in the service
     *
     * @param id The answer's id to search for.
     * @return The thread if found.
     */
    Optional<UserAnswer> findById(final long id);

    /**
     * Get the answers to a thread by the thread's id in the Service.
     *
     * @param thread   The thread to search answers from.
     * @param pageNum  Page number required.
     * @param pageSize Maximum page size.
     * @return The Paginated thread if found.
     * @throws IllegalArgumentException If the page or pageSize are less than 1.
     */
    Pagination<UserAnswer> findByThreadPaginated(final UserThread thread, final int pageNum, final int pageSize);

    /**
     * Provides an upvote to a user answer by both userId and AnswerId in the DB.
     *
     * @param user User that upvote the answer.
     * @param answer Answer that will be upvoted.
     * @throws IllegalArgumentException If user has already voted the answer.
     */
    void upVote(final UserWithoutRoles user, final UserAnswer answer);

    /**
     * Removes a vote from a user answer by both userId and AnswerId in the DB.
     *
     * @param user User that wants to remove their vote.
     * @param answer Answer that will have the vote removed.
     */
    void removeVote(final UserWithoutRoles user, final UserAnswer answer);

    /**
     * Get the existence of a user's answer to a thread exists in the Service.
     *
     * @param thread The thread to check.
     * @param user The user to check for.
     * @return True if the user has replied to the thread. False if the user hasn't.
     */
    boolean hasReplied(final UserThread thread, final UserWithoutRoles user);

    /**
     * Get the existence of a user's vote to an answer in the Service.
     *
     * @param answer The answer to check.
     * @param user The user to check for.
     * @return True if the user has voted. False if the user hasn't.
     */
    boolean hasVoted(final UserAnswer answer, final UserWithoutRoles user);

    // Everything below this line is deprecated and will be deleted in the near
    // future

    /**
     * Get the answers to a thread in the service
     *
     * @param id The answer's id to search for.
     * @return The thread if found.
     */
    @Deprecated
    List<UserAnswer> findByThread(final UserThread id);

    /**
     * Retrieves the total number of answers to a thread in the Service.
     *
     * @param threadId The id of the thread.
     * @return The total number of answers to a thread.
     */
    @Deprecated
    long count(long threadId);

    /**
     * Retrieves a page of the most recent answers to a thread in the Service.
     *
     * @param page     The page number to retrieve (1-indexed).
     * @param pageSize The number of answers per page.
     * @return A list of answers in the specified page.
     * @throws IllegalArgumentException If the page or pageSize are less than 1.
     */
    @Deprecated
    List<UserAnswer> get(final long threadID, final int page, final int pageSize);
}
