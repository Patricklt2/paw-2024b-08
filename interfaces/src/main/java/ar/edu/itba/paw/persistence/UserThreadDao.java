package ar.edu.itba.paw.persistence;

import java.util.List;
import java.util.Optional;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;

public interface UserThreadDao {
    /**
     * Creates a new UserThread in the DB
     * 
     * @implNote The attachments and tags are expected to be already stored.
     * @param user        The user that is creating the thread.
     * @param title       The thread's title.
     * @param body        The thread's body.
     * @param tags        The thread's tags.
     * @param attachments The thread's attachments.
     * @throws InvalidEntryException If the user doesn't exist.
     * @throws IllegalStateException If the generated key is not found.
     * @throws InvalidEntryException If a tag doesn't exist.
     * @throws InvalidEntryException If an attchment doesn't exist.
     * @return The newly created thread.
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
     * @param queryText The text for which hits will be searched for.
     * @param requireAllTerms Indicates whether search will be inclusive or exclusive.
     * @return A list of SearchHits.
     */
    List<SearchHit> searchByText(final String queryText, final boolean requireAllTerms);

    /**
     * Retrieves the threads that have all the specified tags in the DB
     *
     * @param tags The tags' ids to search for.
     * @param pageNum     The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated threads that have the specified tags.
     * @throws IllegalArgumentException If the tags list is empty.
     */
   Pagination<UserThread> findByTagsIdsPaginated(final List<Long> tags, final int pageNum, final int pageSize);

    /**
     * Retrieve the threads by the user's id in the DB
     *
     * @param id The user's id to search for.
     * @param pageNum     The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated threads that the user has created.
     */
   Pagination<UserThread> findByUserIdPaginated(final long id, final int pageNum, final int pageSize);

    /**
     * Retrieves a page of the most recent threads in the DB
     *
     * @param pageNum     The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated threads in the specified page.
     */
   Pagination<UserThread> getPaginated(final int pageNum, final int pageSize);

    /**
     * Marks the answer as correct in the DB
     *
     * @implNote The method doesn't check if the answer belongs to the thread.
     *           That's an application logic responsibility (service).
     * @param thread The thread that the answer belongs to.
     * @param answer The answer to mark as correct.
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

    //Everything below this line is deprecated and will be deleted in the near future

    /**
     * Retrieves the total number of threads in the DB
     *
     * @return The total number of threads.
     */
    @Deprecated
    long count();

    /**
     * Retrieves a page of the most recent threads in the DB
     *
     * @param page     The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of threads in the specified page.
     */
    @Deprecated
    List<UserThread> get(final int page, final int pageSize);

    /**
     * Retrieve the threads by the user's id in the DB
     *
     * @param id The user's id to search for.
     * @return A list of threads that the user has created.
     */
    @Deprecated
    List<UserThread> findByUserId(final long id);

    /**
     * Retrieves the threads that have all the specified tags in the DB
     *
     * @param tags The tags' ids to search for.
     * @return A list of threads that have the specified tags.
     * @throws IllegalArgumentException If the tags list is empty.
     */
    @Deprecated
    List<UserThread> findByTagsIds(final List<Long> tags);

}
