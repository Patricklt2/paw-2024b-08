package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;

import java.math.BigInteger;
import java.util.List;
import java.util.Objects;

public interface UserReportsDao {

    /**
     * Retrieve all the open answer reports in the DB.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of answers per page.
     * @return A list of paginated answer reports
     */
    Pagination<UserAnswerReport> getOpenAnswerReportsPaginated(final int pageNum, final int pageSize);

    /**
     * Retrieve all the approved answer reports in the DB.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of answers per page.
     * @return A list of paginated answer reports
     */
    Pagination<UserAnswerReport> getApprovedAnswerReportsPaginated(final int pageNum, final int pageSize);

    /**
     * Retrieve all the rejected answer reports in the DB.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of answers per page.
     * @return A list of paginated answer reports
     */
    Pagination<UserAnswerReport> getRejectedAnswerReportsPaginated(final int pageNum, final int pageSize);

    /**
     * Retrieve all the answer reports in the DB.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of answers per page.
     * @return A list of paginated answer reports
     */
    Pagination<UserAnswerReport> getAllAnswerReportsPaginated(final int pageNum, final int pageSize);

    /**
     * Set the status of an answer report in the DB.
     *
     * @param userAnswerReport The report to set the status for.
     * @param status           The status to set.
     */
    void setReportStatus(UserAnswerReport userAnswerReport, ReportStatus status);

    /**
     * Reports an answer in the DB.
     *
     * @param user           The user that is reporting the answer.
     * @param reportedAnswer The answer that is being reported.
     * @param reportReason   The reason for the report.
     * @return The newly created report.
     */
    UserAnswerReport reportUserAnswer(final User user, final UserAnswer reportedAnswer, final String reportReason);

    /**
     * Get an answer report by its id in the DB.
     *
     * @param id The report's id to search for.
     * @return The report if found.
     */
    UserAnswerReport findAnswerReport(final long id);

    /**
     * Get the reports to a user's answers in the DB.
     *
     * @param user     The user to search for.
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of reports per page.
     * @return A list of paginated answers' reports.
     */
    Pagination<UserAnswerReport> getAnswerReportsToUserPaginated(final User user, final int pageNum,
                                                                 final int pageSize);


    /**
     * Retrieve all the open thread reports in the DB.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated thread reports
     */
    Pagination<UserThreadReport> getOpenThreadReportsPaginated(final int pageNum, final int pageSize);

    /**
     * Retrieve all the approved thread reports in the DB.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated thread reports
     */
    Pagination<UserThreadReport> getApprovedThreadReportsPaginated(final int pageNum, final int pageSize);

    /**
     * Retrieve all the rejected thread reports in the DB.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated thread reports
     */
    Pagination<UserThreadReport> getRejectedThreadReportsPaginated(final int pageNum, final int pageSize);

    /**
     * Retrieve all the thread reports in the DB.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @return A list of paginated thread reports
     */
    Pagination<UserThreadReport> getAllThreadReportsPaginated(final int pageNum, final int pageSize);


    /**
     * Reports a thread in the DB.
     *
     * @param user           The user that is reporting the thread.
     * @param reportedThread The thread that is being reported.
     * @param reportReason   The reason for the report.
     * @return The newly created report.
     */
    UserThreadReport reportUserThread(final User user, final UserThread reportedThread, final String reportReason);

    /**
     * Retrieves a thread report by its id in the DB.
     *
     * @param id The report's id to search for.
     * @return The report if found.
     */
    UserThreadReport findThreadReport(final long id);

    /**
     * Retrieves the reports of a user's threads by its id in the DB.
     *
     * @param user  The user to search for.
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of reports per page.
     * @return A list of paginated threads' reports.
     */
    Pagination<UserThreadReport> getThreadReportsToUserPaginated(final User user, final int pageNum,
                                                                 final int pageSize);

    /**
     * Set the status of a thread report in the DB.
     *
     * @param userThreadReport The report to set the status for.
     * @param status           The status to set.
     */
    void setReportStatus(UserThreadReport userThreadReport, ReportStatus status);

    /**
     * Report an article in the DB.
     *
     * @param user    The user that is reporting the article.
     * @param article The article to report.
     * @param reason  The reason for the report.
     * @return The newly created UserArticleReport.
     * @throws InvalidEntryException If the report already exists in the DB.
     */
    UserArticleReport report(final User user, final UserArticle article, final String reason);

    /**
     * Set the status of an article report in the DB.
     *
     * @param report The article report to set the status for.
     * @param status The status to set.
     */
    void setReportStatus(UserArticleReport report, ReportStatus status);

    /**
     * Retrieve all the open article reports in the DB.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of articles per page.
     * @return A list of paginated article reports.
     */
    Pagination<UserArticleReport> getOpenArticleReportsPaginated(final int pageNum, final int pageSize);

    /**
     * Retrieve all the approved article reports in the DB.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of articles per page.
     * @return A list of paginated article reports.
     */
    Pagination<UserArticleReport> getApprovedArticleReportsPaginated(final int pageNum, final int pageSize);

    /**
     * Retrieve all the rejected article reports in the DB.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of articles per page.
     * @return A list of paginated article reports.
     */
    Pagination<UserArticleReport> getRejectedArticleReportsPaginated(final int pageNum, final int pageSize);

    /**
     * Retrieve all the article reports in the DB.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of articles per page.
     * @return A list of paginated article reports.
     */
    Pagination<UserArticleReport> getAllArticleReportsPaginated(final int pageNum, final int pageSize);

    /**
     * Retrieve an article report by its id in the DB.
     *
     * @param id The report's id to search for.
     * @return The report if found.
     */
    UserArticleReport findArticleReport(final long id);

    /**
     * Retrieve paginated reports of articles associated with a specific user in the DB.
     *
     * @param user     The user whose article reports to retrieve.
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of reports per page.
     * @return A list of paginated article reports for the user.
     */
    Pagination<UserArticleReport> getArticleReportsToUserPaginated(final User user, final int pageNum, final int pageSize);
}
