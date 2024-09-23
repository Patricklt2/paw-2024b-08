package ar.edu.itba.paw.persistence;

import java.util.List;
import java.util.Map;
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
   * @param queryText       The text for which hits will be searched for.
   * @param requireAllTerms Indicates whether search will be inclusive or
   *                        exclusive.
   * @return A list of UserThreads.
   */
  List<UserThread> searchByText(final String queryText, final boolean requireAllTerms);

  /**
   * Retrieves the threads that have all the specified tags in the DB
   *
   * @param tags     The tags' ids to search for.
   * @param pageNum  The page number to retrieve (1-indexed).
   * @param pageSize The number of threads per page.
   * @return A list of paginated threads that have the specified tags.
   * @throws IllegalArgumentException If the tags list is empty.
   */
  Pagination<UserThread> findByTagsIdsPaginated(final List<Long> tags, final int pageNum, final int pageSize);

  /**
   * Retrieve the threads by the user's id in the DB
   *
   * @param id       The user's id to search for.
   * @param pageNum  The page number to retrieve (1-indexed).
   * @param pageSize The number of threads per page.
   * @return A list of paginated threads that the user has created.
   */
  Pagination<UserThread> findByUserIdPaginated(final long id, final int pageNum, final int pageSize);

  /**
   * Retrieves a page of the most recent threads in the DB
   *
   * @param pageNum  The page number to retrieve (1-indexed).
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

  /**
   *
   */
  UserThreadReport reportUserThread(final UserWithoutRoles user, final UserThread reportedThread, final String reportReason);

  /**
   *
   */
  Pagination<UserThreadReport> getThreadReportsPaginated(final int pageNum, final int pageSize);

  /**
   *
   */
  Optional<UserThreadReport> getThreadReportById(final long reportId);

  /**
   *
   * @param userId
   * @param pageNum
   * @param pageSize
   * @return
   */
  Pagination<UserThreadReport> getThreadReportsToUserIdPaginated(final long userId, final int pageNum, final int pageSize);

  /**
   *
   * @param userThreadReport
   * @param status
   */
  void setReportStatus(UserThreadReport userThreadReport, ReportStatus status);
}
