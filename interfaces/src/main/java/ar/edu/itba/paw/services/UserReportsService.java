package ar.edu.itba.paw.services;

import ar.edu.itba.paw.models.*;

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
     * @param user     The user to search for.
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of reports per page.
     * @return A list of paginated answers' reports.
     */
    Pagination<UserAnswerReport> getAnswerReportsToUserPaginated(final User user, final int pageNum,
                                                                 final int pageSize);

    /**
     * Retrieve all the open answer reports in the Service.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of answers per page.
     * @return A list of paginated answer reports
     */
    Pagination<UserAnswerReport> getOpenAnswerReportsPaginated(final int pageNum, final int pageSize);

    /**
     * Retrieve all the approved answer reports in the Service.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of answers per page.
     * @return A list of paginated answer reports
     */
    Pagination<UserAnswerReport> getApprovedAnswerReportsPaginated(final int pageNum, final int pageSize);

    /**
     * Retrieve all the rejected answer reports in the Service.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of answers per page.
     * @return A list of paginated answer reports
     */
    Pagination<UserAnswerReport> getRejectedAnswerReportsPaginated(final int pageNum, final int pageSize);

    /**
     * Retrieve all the answer reports in the Service.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of answers per page.
     * @return A list of paginated answer reports
     */
    Pagination<UserAnswerReport> getAllAnswerReportsPaginated(final int pageNum, final int pageSize);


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
     * @param user   The user to search for.
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of reports per page.
     * @return
     */
    Pagination<UserThreadReport> getThreadReportsToUserPaginated(final User user, final int pageNum,
                                                                 final int pageSize);

    /**
     * Retrieve all the open thread reports in the Service.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated thread reports
     */
    Pagination<UserThreadReport> getOpenThreadReportsPaginated(final int pageNum, final int pageSize);

    /**
     * Retrieve all the approved thread reports in the Service.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated thread reports
     */
    Pagination<UserThreadReport> getApprovedThreadReportsPaginated(final int pageNum, final int pageSize);

    /**
     * Retrieve all the rejected thread reports in the Service.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated thread reports
     */
    Pagination<UserThreadReport> getRejectedThreadReportsPaginated(final int pageNum, final int pageSize);

    /**
     * Retrieve all the thread reports in the Service.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated thread reports
     */
    Pagination<UserThreadReport> getAllThreadReportsPaginated(final int pageNum, final int pageSize);

    /**
     * Accepts a user answer report and hides the associated answer in the service.
     *
     * @param userAnswerReport The report to be accepted.
     */
    void acceptAndHideUserAnswerReport(final UserAnswerReport userAnswerReport);

    /**
     * Accepts a user answer report, hides the associated answer, and blocks the user who posted it in the service.
     *
     * @param userAnswerReport The report to be accepted.
     */
    void acceptHideAndBlockUserAnswerReport(final UserAnswerReport userAnswerReport);

    /**
     * Rejects a user answer report without taking further action on the answer or the user in the service.
     *
     * @param userAnswerReport The report to be rejected.
     */
    void rejectUserAnswerReport(final UserAnswerReport userAnswerReport);

    /**
     * Rejects a user answer report and unhides the associated answer if it was hidden in the service.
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
     * Accepts a user thread report, hides the associated thread, and blocks the user who posted it in the service.
     *
     * @param userThreadReport The report to be accepted.
     */
    void acceptHideAndBlockUserThreadReport(final UserThreadReport userThreadReport);

    /**
     * Rejects a user thread report without taking further action on the thread or the user in the service.
     *
     * @param userThreadReport The report to be rejected.
     */
    void rejectUserThreadReport(final UserThreadReport userThreadReport);

    /**
     * Rejects a user thread report and unhides the associated thread if it was hidden in the service.
     *
     * @param userThreadReport The report to be rejected.
     */
    void rejectAndUnhideUserThreadReport(final UserThreadReport userThreadReport);
}
