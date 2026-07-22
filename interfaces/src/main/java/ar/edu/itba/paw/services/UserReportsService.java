package ar.edu.itba.paw.services;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.exceptions.NotFoundException;

public interface UserReportsService {
    /**
     * Adds a new report to the answer in the service.
     *
     * @param user           The user that is reporting.
     * @param reportedAnswer The answer to report.
     * @param reportReason   The reason for the report.
     * @return The newly created report.
     */
    UserAnswerReport reportUserAnswer(final User user, final UserAnswer reportedAnswer, final String reportReason);

    /**
     * Get an answer report by id in the service.
     *
     * @param id The answer report's id to search for.
     * @return The answer report if found.
     */
    UserAnswerReport getAnswerReportById(final long id);

    /**
     * Get all the answers' reports to a user in the service.
     *
     * @param user  The user to search for.
     * @param start The first index to retrieve.
     * @param limit The upper limit of reports to retrieve.
     * @return A list of paginated answers' reports.
     */
    Pagination<UserAnswerReport> getAnswerReportsToUserPaginated(final User user, final int start,
            final int limit);

    /**
     * Retrieve all the open answer reports in the Service.
     *
     * @param start The first index to retrieve.
     * @param limit The upper limit of reports to retrieve.
     * @return A list of paginated answer reports
     */
    Pagination<UserAnswerReport> getOpenAnswerReportsPaginated(final int start, final int limit);

    /**
     * Retrieve all the approved answer reports in the Service.
     *
     * @param start The first index to retrieve.
     * @param limit The upper limit of reports to retrieve.
     * @return A list of paginated answer reports
     */
    Pagination<UserAnswerReport> getApprovedAnswerReportsPaginated(final int start, final int limit);

    /**
     * Retrieve all the rejected answer reports in the Service.
     *
     * @param start The first index to retrieve.
     * @param limit The upper limit of reports to retrieve.
     * @return A list of paginated answer reports
     */
    Pagination<UserAnswerReport> getRejectedAnswerReportsPaginated(final int start, final int limit);

    /**
     * Retrieve all the answer reports in the Service.
     *
     * @param start The first index to retrieve.
     * @param limit The upper limit of reports to retrieve.
     * @return A list of paginated answer reports
     */
    Pagination<UserAnswerReport> getAllAnswerReportsPaginated(final int start, final int limit);

    /**
     * Report an article in the service.
     *
     * @param user    The user that is reporting the article.
     * @param article The article to report.
     * @param reason  The reason for the report.
     * @return The newly created UserArticleReport.
     * @throws IllegalArgumentException If the report already exists in the service.
     */
    UserArticleReport report(final User user, final UserArticle article, final String reason);

    /**
     * Reports a thread in the service.
     *
     * @param user           The user that is reporting the thread.
     * @param reportedThread The thread that is being reported.
     * @param reportReason   The reason for the report.
     * @return The newly created report.
     */
    UserThreadReport reportUserThread(final User user, final UserThread reportedThread, final String reportReason);

    /**
     * Get a thread report by its id in the service.
     *
     * @param reportId The report's id to search for.
     * @return The report if found.
     */
    UserThreadReport getThreadReportById(final long reportId);

    /**
     * Get all the user's thread with reports in the service.
     *
     * @param user  The user to search for.
     * @param start The first index to retrieve.
     * @param limit The upper limit of reports to retrieve.
     * @return
     */
    Pagination<UserThreadReport> getThreadReportsToUserPaginated(final User user, final int start,
            final int limit);

    /**
     * Retrieve all the open thread reports in the Service.
     *
     * @param start The first index to retrieve.
     * @param limit The upper limit of reports to retrieve.
     * @return A list of paginated thread reports
     */
    Pagination<UserThreadReport> getOpenThreadReportsPaginated(final int start, final int limit);

    /**
     * Retrieve all the approved thread reports in the Service.
     *
     * @param start The first index to retrieve.
     * @param limit The upper limit of reports to retrieve.
     * @return A list of paginated thread reports
     */
    Pagination<UserThreadReport> getApprovedThreadReportsPaginated(final int start, final int limit);

    /**
     * Retrieve all the rejected thread reports in the Service.
     *
     * @param start The first index to retrieve.
     * @param limit The upper limit of reports to retrieve.
     * @return A list of paginated thread reports
     */
    Pagination<UserThreadReport> getRejectedThreadReportsPaginated(final int start, final int limit);

    /**
     * Retrieve all the thread reports in the Service.
     *
     * @param start The first index to retrieve.
     * @param limit The upper limit of reports to retrieve.
     * @return A list of paginated thread reports
     */
    Pagination<UserThreadReport> getAllThreadReportsPaginated(final int start, final int limit);

    /**
     * Accepts a user answer report and hides the associated answer in the service.
     *
     * @param userAnswerReport The report to be accepted.
     */
    void acceptAndHideUserAnswerReport(final UserAnswerReport userAnswerReport);

    /**
     * Accepts a user answer report, hides the associated answer, and blocks the
     * user who posted it in the service.
     *
     * @param userAnswerReport The report to be accepted.
     */
    void acceptHideAndBlockUserAnswerReport(final UserAnswerReport userAnswerReport);

    /**
     * Rejects a user answer report without taking further action on the answer or
     * the user in the service.
     *
     * @param userAnswerReport The report to be rejected.
     */
    void rejectUserAnswerReport(final UserAnswerReport userAnswerReport);

    /**
     * Rejects a user answer report and unhides the associated answer if it was
     * hidden in the service.
     *
     * @param userAnswerReport The report to be rejected.
     */
    void rejectAndUnhideUserAnswerReport(final UserAnswerReport userAnswerReport);

    /**
     * Accepts a user thread report and hides the associated thread in the service.
     *
     * @param userThreadReport The report to be accepted.
     */
    void acceptAndHideUserThreadReport(final UserThreadReport userThreadReport);

    /**
     * Accepts a user thread report, hides the associated thread, and blocks the
     * user who posted it in the service.
     *
     * @param userThreadReport The report to be accepted.
     */
    void acceptHideAndBlockUserThreadReport(final UserThreadReport userThreadReport);

    /**
     * Rejects a user thread report without taking further action on the thread or
     * the user in the service.
     *
     * @param userThreadReport The report to be rejected.
     */
    void rejectUserThreadReport(final UserThreadReport userThreadReport);

    /**
     * Rejects a user thread report and unhides the associated thread if it was
     * hidden in the service.
     *
     * @param userThreadReport The report to be rejected.
     */
    void rejectAndUnhideUserThreadReport(final UserThreadReport userThreadReport);

    /**
     * Accepts a user article report and hides the associated article in the
     * service.
     *
     * @param userArticleReport The report to be accepted.
     */
    void acceptAndHideUserArticleReport(final UserArticleReport userArticleReport);

    /**
     * Accepts a user article report, hides the associated article, and blocks the
     * user who posted it in the service.
     *
     * @param userArticleReport The report to be accepted.
     */
    void acceptHideAndBlockUserArticleReport(final UserArticleReport userArticleReport);

    /**
     * Rejects a user article report without taking further action on the article or
     * the user in the service.
     *
     * @param userArticleReport The report to be rejected.
     */
    void rejectUserArticleReport(final UserArticleReport userArticleReport);

    /**
     * Rejects a user article report and unhides the associated article if it was
     * hidden in the service.
     *
     * @param userArticleReport The report to be rejected.
     */
    void rejectAndUnhideUserArticleReport(final UserArticleReport userArticleReport);

    /**
     * Retrieve all the open article reports in the DB.
     *
     * @param start The first index to retrieve.
     * @param limit The upper limit of reports to retrieve.
     * @return A list of paginated article reports.
     */
    Pagination<UserArticleReport> getOpenArticleReportsPaginated(final int start, final int limit);

    /**
     * Retrieve all the approved article reports in the DB.
     *
     * @param start The first index to retrieve.
     * @param limit The upper limit of reports to retrieve.
     * @return A list of paginated article reports.
     */
    Pagination<UserArticleReport> getApprovedArticleReportsPaginated(final int start, final int limit);

    /**
     * Retrieve all the rejected article reports in the DB.
     *
     * @param start The first index to retrieve.
     * @param limit The upper limit of reports to retrieve.
     * @return A list of paginated article reports.
     */
    Pagination<UserArticleReport> getRejectedArticleReportsPaginated(final int start, final int limit);

    /**
     * Retrieve all the article reports in the DB.
     *
     * @param start The first index to retrieve.
     * @param limit The upper limit of reports to retrieve.
     * @return A list of paginated article reports.
     */
    Pagination<UserArticleReport> getAllArticleReportsPaginated(final int start, final int limit);

    /**
     * Retrieve an article report by its id in the DB.
     *
     * @param articleId The report's id to search for.
     * @return The report if found.
     */
    UserArticleReport getArticleReportById(final long articleId);

    /**
     * Retrieve paginated reports of articles associated with a specific user in the
     * DB.
     *
     * @param user  The user whose article reports to retrieve.
     * @param start The first index to retrieve.
     * @param limit The upper limit of reports to retrieve.
     * @return A list of paginated article reports for the user.
     */
    Pagination<UserArticleReport> getArticleReportsToUserPaginated(final User user, final int start,
            final int limit);

    /**
     * Set a report as approved in the service.
     *
     * @param report The report to approve.
     */
    void approve(final UserThreadReport report);

    /**
     * Set a report as approved in the service.
     *
     * @param report The report to approve.
     */
    void approve(final UserAnswerReport report);

    /**
     * Set a report as approved in the service.
     *
     * @param report The report to approve.
     */
    void approve(final UserArticleReport report);

    /**
     * Set a report as rejected in the service.
     *
     * @param report The report to reject.
     */
    void reject(final UserThreadReport report);

    /**
     * Set a report as rejected in the service.
     *
     * @param report The report to reject.
     */
    void reject(final UserAnswerReport report);

    /**
     * Set a report as rejected in the service.
     *
     * @param report The report to reject.
     */
    void reject(final UserArticleReport report);

    /**
     * Retrieve a page of thread reports filtered by status in the service.
     *
     * @param status The status to filter by ({@code OPEN}, {@code APPROVED},
     *               {@code REJECTED}; defaults to all). Case-insensitive.
     * @param start  The first index to retrieve.
     * @param limit  The upper limit of reports to retrieve.
     * @return A list of paginated thread reports.
     */
    Pagination<UserThreadReport> getThreadReportsPaginated(final String status, final int start, final int limit);

    /**
     * Retrieve a page of answer reports filtered by status in the service.
     *
     * @param status The status to filter by ({@code OPEN}, {@code APPROVED},
     *               {@code REJECTED}; defaults to all). Case-insensitive.
     * @param start  The first index to retrieve.
     * @param limit  The upper limit of reports to retrieve.
     * @return A list of paginated answer reports.
     */
    Pagination<UserAnswerReport> getAnswerReportsPaginated(final String status, final int start, final int limit);

    /**
     * Retrieve a page of article reports filtered by status in the service.
     *
     * @param status The status to filter by ({@code OPEN}, {@code APPROVED},
     *               {@code REJECTED}; defaults to all). Case-insensitive.
     * @param start  The first index to retrieve.
     * @param limit  The upper limit of reports to retrieve.
     * @return A list of paginated article reports.
     */
    Pagination<UserArticleReport> getArticleReportsPaginated(final String status, final int start, final int limit);

    /**
     * Get a thread report by id in the service, or fail.
     *
     * @param id The report's id to search for.
     * @return The report if found.
     * @throws NotFoundException If the report doesn't exist.
     */
    UserThreadReport getThreadReportByIdOrThrow(final long id);

    /**
     * Get an answer report by id in the service, or fail.
     *
     * @param id The report's id to search for.
     * @return The report if found.
     * @throws NotFoundException If the report doesn't exist.
     */
    UserAnswerReport getAnswerReportByIdOrThrow(final long id);

    /**
     * Get an article report by id in the service, or fail.
     *
     * @param id The report's id to search for.
     * @return The report if found.
     * @throws NotFoundException If the report doesn't exist.
     */
    UserArticleReport getArticleReportByIdOrThrow(final long id);

    /**
     * Change a thread report's status in the service.
     *
     * @param report The report to update.
     * @param status The target status ({@code APPROVED} or {@code REJECTED}).
     *               Case-insensitive.
     * @throws IllegalArgumentException If the status isn't approve/reject.
     */
    void changeStatus(final UserThreadReport report, final String status);

    /**
     * Change an answer report's status in the service.
     *
     * @param report The report to update.
     * @param status The target status ({@code APPROVED} or {@code REJECTED}).
     *               Case-insensitive.
     * @throws IllegalArgumentException If the status isn't approve/reject.
     */
    void changeStatus(final UserAnswerReport report, final String status);

    /**
     * Change an article report's status in the service.
     *
     * @param report The report to update.
     * @param status The target status ({@code APPROVED} or {@code REJECTED}).
     *               Case-insensitive.
     * @throws IllegalArgumentException If the status isn't approve/reject.
     */
    void changeStatus(final UserArticleReport report, final String status);

    /**
     * Report a thread by its id in the service, resolving the thread internally.
     *
     * @param user     The user that is reporting the thread.
     * @param threadId The id of the thread to report.
     * @param reason   The reason for the report.
     * @return The newly created report.
     * @throws NotFoundException If the thread doesn't exist.
     */
    UserThreadReport reportThreadById(final User user, final long threadId, final String reason);

    /**
     * Report an answer by its id in the service, resolving the answer internally.
     *
     * @param user     The user that is reporting the answer.
     * @param answerId The id of the answer to report.
     * @param reason   The reason for the report.
     * @return The newly created report.
     * @throws NotFoundException If the answer doesn't exist.
     */
    UserAnswerReport reportAnswerById(final User user, final long answerId, final String reason);

    /**
     * Report an article by its id in the service, resolving the article internally.
     *
     * @param user      The user that is reporting the article.
     * @param articleId The id of the article to report.
     * @param reason    The reason for the report.
     * @return The newly created report.
     * @throws NotFoundException If the article doesn't exist.
     */
    UserArticleReport reportArticleById(final User user, final long articleId, final String reason);
}
