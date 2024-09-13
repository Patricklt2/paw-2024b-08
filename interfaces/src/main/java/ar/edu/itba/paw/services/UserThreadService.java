package ar.edu.itba.paw.services;

import java.util.List;
import java.util.Optional;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.exceptions.InvalidAttachmentTypeException;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;
import ar.edu.itba.paw.models.exceptions.NotFoundException;

public interface UserThreadService {
    /**
     * Creates a new UserThread in the service
     *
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
    UserThread create(final UserWithoutRoles user, final String title, final String body, final List<String> tags,
                      final List<byte[]> attachments);


    /**
     * Get the UserThread by id in the service
     *
     * @param id The thread's id to search for.
     * @return The thread if found.
     */
    Optional<UserThread> findById(final long id);

    /**
     * Search the threads by text in the Service.
     *
     * @param requireAllTerms Indicates whether search will be inclusive or exclusive.
     * @param queryText The text for which hits will be searched for.
     * @return A list of SearchHits.
     */
    List<SearchHit> searchByText(final String queryText, final boolean requireAllTerms);

    /**
     * Retrieves the threads that have all the specified tags in the Service
     *
     * @param tags The tags to search for.
     * @param pageNum     The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated threads that have the specified tags.
     * @throws IllegalArgumentException If the tags list is empty.
     * @throws IllegalArgumentException If the page or pageSize are less than 1.
     */
    Pagination<UserThread> findByTagsPaginated(final List<Tag> tags, final int pageNum, final int pageSize);

    /**
     * Retrieve the threads by the user's id in the Service
     *
     * @param user The user's threads to search for.
     * @param pageNum     The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated threads that the user has created.
     * @throws IllegalArgumentException If the page or pageSize are less than 1.
     */
    Pagination<UserThread> findByUserPaginated(final User user, final int pageNum, final int pageSize);

    /**
     * Retrieves a page of the most recent threads in the Service
     *
     * @param pageNum     The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated threads in the specified page.
     * @throws IllegalArgumentException If the page or pageSize are less than 1.
     */
    Pagination<UserThread> getPaginated(final int pageNum, final int pageSize);

    /**
     * Deletes a thread in the Service.
     *
     * @param threadId ID of the thread to be deleted.
     */
    void deleteByThreadId(final long threadId);

    /**
     * Closes a thread in the Service.
     *
     * @param threadId ID of the thread to be closed.
     * @throws IllegalArgumentException If the thread is already closed.
     */
    void closeThreadById(final long threadId);


    /**
     * Marks the answer as correct in the service
     *
     * @param thread The thread that the answer belongs to.
     * @param answer The answer to mark as correct.
     * @throws IllegalArgumentException If the answer doesn't belong to the thread.
     */
    void markCorrect(final UserThread thread, final UserAnswer answer);

    //Everything below this line is deprecated and will be deleted in the near future

    /**
     * Retrieves the total number of threads in the service
     *
     * @return The total number of threads.
     */
    @Deprecated
    long count();

    /**
     * Retrieves a page of the most recent threads in the service
     *
     * @param page     The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of threads in the specified page.
     * @throws IllegalArgumentException If the page or pageSize are less than 1.
     */
    @Deprecated
    List<UserThread> get(final int page, final int pageSize);

    /**
     * Get the threads by a user in the service
     *
     * @param user The user's threads to search for.
     * @return A list of threads that the user has created.
     */
    @Deprecated
    List<UserThread> findByUser(final User user);

    /**
     * Retrieves the threads that have all the specified tags in the service
     *
     * @param tags The tags to search for.
     * @return A list of threads that have the specified tags.
     * @throws IllegalArgumentException If the tags list is empty.
     */
    @Deprecated
    List<UserThread> findByTags(final List<Tag> tags);
}
