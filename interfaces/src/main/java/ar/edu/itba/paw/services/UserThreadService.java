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
     * Get a UserThread by id in the service, or fail.
     *
     * @param id The thread's id to search for.
     * @return The thread if found.
     * @throws NotFoundException If the thread doesn't exist.
     */
    UserThread getById(final long id);

    /**
     * Get a visible UserThread by id in the service, or fail.
     *
     * @param id The thread's id to search for.
     * @return The thread if found and visible.
     * @throws NotFoundException If the thread doesn't exist or is hidden.
     */
    UserThread getVisibleById(final long id);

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
     * Search the threads by text and tags in the Service
     *
     * @param queryText       The text for which hits will be searched for.
     * @param requireAllTerms Indicates whether search will be inclusive or
     *                        exclusive.
     * @return A list of UserThreads.
     */
    List<UserThread> searchByTextAndTags(final String queryText, final List<Tag> tags, final boolean requireAllTerms);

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
     * Set whether a thread is closed in the service. No-op if the thread is already
     * in the target state.
     *
     * @param thread The thread to update.
     * @param closed Whether the thread should be closed.
     */
    void setClosed(final UserThread thread, final boolean closed);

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
     * Retrieves a page of threads in the Service for a listing request, routing
     * between community / user / tag / full-text searches as appropriate.
     *
     * @param start         The first index to retrieve.
     * @param limit         The upper limit of threads to retrieve.
     * @param search        The full-text search query (may be empty).
     * @param tags          The tag names to filter by (may be empty).
     * @param username      The author to filter by, or {@code null}.
     * @param communityName The community to filter by, or {@code null}.
     * @param order         The ordering key (see {@link #getPaginated}).
     * @return A list of paginated threads matching the request.
     * @throws NotFoundException If the requested community or user doesn't exist.
     */
    Pagination<UserThread> list(final int start, final int limit, final String search, final List<String> tags,
            final String username, final String communityName, final String order);

    /**
     * Retrieves a page of threads in the Service, in the given order.
     *
     * @param start The first index to retrieve.
     * @param limit The upper limit of threads to retrieve.
     * @param order The ordering key ({@code newer}, {@code older},
     *              {@code most_answers}, {@code least_answers}; defaults to
     *              trending).
     * @return A list of paginated threads in the specified page.
     */
    Pagination<UserThread> getPaginated(final int start, final int limit, final String order);

    /**
     * Retrieves a page of community threads in the Service, in the given order.
     *
     * @param start     The first index to retrieve.
     * @param limit     The upper limit of threads to retrieve.
     * @param community The community to search for.
     * @param order     The ordering key ({@code newer}, {@code older},
     *                  {@code most_answers}, {@code least_answers}; defaults to
     *                  trending).
     * @return A list of paginated threads in the specified page.
     */
    Pagination<UserThread> getByCommunityPaginated(final int start, final int limit, final Community community,
            final String order);

    /**
     * Retrieve the threads by a user in the Service, in the given order.
     *
     * @param user  The user to search for.
     * @param start The first index to retrieve.
     * @param limit The upper limit of threads to retrieve.
     * @param order The ordering key ({@code newer}, {@code older},
     *              {@code most_answers}, {@code least_answers}; defaults to
     *              trending).
     * @return A list of paginated threads that the user has created.
     */
    Pagination<UserThread> findByUserPaginated(final User user, final int start, final int limit,
            final String order);

    /**
     * Retrieves a page of threads in the Service, ordered by creation date
     * ascending.
     *
     * @param start The first index to retrieve.
     * @param limit The upper limit of threads to retrieve.
     * @return A list of paginated threads in the specified page.
     */
    Pagination<UserThread> getPaginatedCreatedAtAsc(final int start, final int limit);

    /**
     * Retrieves a page of threads in the Service, ordered by creation date
     * descending.
     *
     * @param start The first index to retrieve.
     * @param limit The upper limit of threads to retrieve.
     * @return A list of paginated threads in the specified page.
     */
    Pagination<UserThread> getPaginatedCreatedAtDesc(final int start, final int limit);

    /**
     * Retrieves a page of threads in the Service, ordered by answer amount
     * ascending.
     *
     * @param start The first index to retrieve.
     * @param limit The upper limit of threads to retrieve.
     * @return A list of paginated threads in the specified page.
     */
    Pagination<UserThread> getPaginatedAnswerCountAsc(final int start, final int limit);

    /**
     * Retrieves a page of threads in the Service, ordered by answer amount
     * descending.
     *
     * @param start The first index to retrieve.
     * @param limit The upper limit of threads to retrieve.
     * @return A list of paginated threads in the specified page.
     */
    Pagination<UserThread> getPaginatedAnswerCountDesc(final int start, final int limit);

    /**
     * Retrieves a page of threads in the service, ordered by popularity.
     *
     * @param start The first index to retrieve.
     * @param limit The upper limit of threads to retrieve.
     * @return A list of paginated threads in the specified page.
     */
    Pagination<UserThread> getPaginatedTrending(final int start, final int limit);

    /**
     * Retrieves a page of community threads in the Service, ordered by creation
     * date ascending.
     *
     * @param start     The first index to retrieve.
     * @param limit     The upper limit of threads to retrieve.
     * @param community The community to search for.
     * @return A list of paginated threads in the specified page.
     */
    Pagination<UserThread> getByCommunityPaginatedCreatedAtAsc(final int start, final int limit,
            Community community);

    /**
     * Retrieves a page of community threads in the Service, ordered by creation
     * date descending.
     *
     * @param start     The first index to retrieve.
     * @param limit     The upper limit of threads to retrieve.
     * @param community The community to search for.
     * @return A list of paginated threads in the specified page.
     */
    Pagination<UserThread> getByCommunityPaginatedCreatedAtDesc(final int start, final int limit,
            Community community);

    /**
     * Retrieves a page of community threads in the Service, ordered by answer
     * amount ascending.
     *
     * @param start     The first index to retrieve.
     * @param limit     The upper limit of threads to retrieve.
     * @param community The community to search for.
     * @return A list of paginated threads in the specified page.
     */
    Pagination<UserThread> getByCommunityPaginatedAnswerCountAsc(final int start, final int limit,
            Community community);

    /**
     * Retrieves a page of community threads in the Service, ordered by answer
     * amount descending.
     *
     * @param start     The first index to retrieve.
     * @param limit     The upper limit of threads to retrieve.
     * @param community The community to search for.
     * @return A list of paginated threads in the specified page.
     */
    Pagination<UserThread> getByCommunityPaginatedAnswerCountDesc(final int start, final int limit,
            Community community);

    /**
     * Retrieves a page of community threads in the Service, ordered by popularity.
     *
     * @param start     The first index to retrieve.
     * @param limit     The upper limit of threads to retrieve.
     * @param community The community to search for.
     * @return A list of paginated threads in the specified page.
     */
    Pagination<UserThread> getByCommunityPaginatedTrending(final int start, final int limit, Community community);

    /**
     * Retrieve the threads by a user in the service, ordered by creation date
     * ascending.
     *
     * @param user  The user to search for.
     * @param start The first index to retrieve.
     * @param limit The upper limit of threads to retrieve.
     * @return A list of paginated threads that the user has created.
     */
    Pagination<UserThread> findByUserPaginatedCreatedAtAsc(final User user, final int start, final int limit);

    /**
     * Retrieve the threads by a user in the service, ordered by creation date
     * descending.
     *
     * @param user  The user to search for.
     * @param start The first index to retrieve.
     * @param limit The upper limit of threads to retrieve.
     * @return A list of paginated threads that the user has created.
     */
    Pagination<UserThread> findByUserPaginatedCreatedAtDesc(final User user, final int start, final int limit);

    /**
     * Retrieve the threads by a user in the service, ordered by answer count
     * ascending.
     *
     * @param user  The user to search for.
     * @param start The first index to retrieve.
     * @param limit The upper limit of threads to retrieve.
     * @return A list of paginated threads that the user has created.
     */
    Pagination<UserThread> findByUserPaginatedAnswerCountAsc(final User user, final int start, final int limit);

    /**
     * Retrieve the threads by a user in the service, ordered by answer count
     * descending.
     *
     * @param user  The user to search for.
     * @param start The first index to retrieve.
     * @param limit The upper limit of threads to retrieve.
     * @return A list of paginated threads that the user has created.
     */
    Pagination<UserThread> findByUserPaginatedAnswerCountDesc(final User user, final int start, final int limit);

    /**
     * Retrieve the threads by a user in the service, ordered by popularity.
     *
     * @param user  The user to search for.
     * @param start The first index to retrieve.
     * @param limit The upper limit of threads to retrieve.
     * @return A list of paginated threads that the user has created.
     */
    Pagination<UserThread> findByUserPaginatedTrending(final User user, final int start, final int limit);

    /**
     * Retrieves the threads that have all the specified tags in the service,
     * ordered by creation date ascending
     *
     * @param tags  The tags to search for.
     * @param start The first index to retrieve.
     * @param limit The upper limit of threads to retrieve.
     * @return A list of paginated threads that have the specified tags.
     * @throws IllegalArgumentException If the tags list is empty.
     */
    Pagination<UserThread> findByTagsPaginatedCreatedAtAsc(final List<Tag> tags, final int start, final int limit);

    /**
     * Retrieves the threads that have all the specified tags in the service,
     * ordered by creation date descending
     *
     * @param tags  The tags to search for.
     * @param start The first index to retrieve.
     * @param limit The upper limit of threads to retrieve.
     * @return A list of paginated threads that have the specified tags.
     * @throws IllegalArgumentException If the tags list is empty.
     */
    Pagination<UserThread> findByTagsPaginatedCreatedAtDesc(final List<Tag> tags, final int start,
            final int limit);

    /**
     * Retrieves the threads that have all the specified tags in the service,
     * ordered by answer amount ascending
     *
     * @param tags  The tags to search for.
     * @param start The first index to retrieve.
     * @param limit The upper limit of threads to retrieve.
     * @return A list of paginated threads that have the specified tags.
     * @throws IllegalArgumentException If the tags list is empty.
     */
    Pagination<UserThread> findByTagsPaginatedAnswerCountAsc(final List<Tag> tags, final int start,
            final int limit);

    /**
     * Retrieves the threads that have all the specified tags in the service,
     * ordered by answer amount descending
     *
     * @param tags  The tags to search for.
     * @param start The first index to retrieve.
     * @param limit The upper limit of threads to retrieve.
     * @return A list of paginated threads that have the specified tags.
     * @throws IllegalArgumentException If the tags list is empty.
     */
    Pagination<UserThread> findByTagsPaginatedAnswerCountDesc(final List<Tag> tags, final int start,
            final int limit);

    /**
     * Retrieves the threads that have all the specified tags in the service,
     * ordered by popularity
     *
     * @param tags  The tags to search for.
     * @param start The first index to retrieve.
     * @param limit The upper limit of threads to retrieve.
     * @return A list of paginated threads that have the specified tags.
     * @throws IllegalArgumentException If the tags list is empty.
     */
    Pagination<UserThread> findByTagsPaginatedTrending(final List<Tag> tags, final int start, final int limit);

    /**
     * Retrieve a random thread with potential to new answers in the service.
     * 
     * @implNote Potential threads must be created in the last week, be open and
     *           visible, have less than 3 answers and no answer marked as correct.
     * @return A random thread, if no thread matches the criteria, an empty optional
     */
    UserThread getRandomThread();

    /**
     * Retrieve a random thread in a community
     *
     * @param community Community to get the random thread from
     * @return Returns a random thread from a given community
     */
    UserThread getRandomThreadInCommunity(final Community community);
}
