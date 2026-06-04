package ar.edu.itba.paw.services;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;
import ar.edu.itba.paw.models.exceptions.NotFoundException;
import ar.edu.itba.paw.persistence.UserReportsDao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserReportsServiceImpl implements UserReportsService {
    private final UserReportsDao userReportsDao;

    private final UserAnswerService userAnswerService;
    private final UserThreadService userThreadService;
    private final UserArticleService userArticleService;
    private final UserService userService;

    private final static Logger LOGGER = LoggerFactory.getLogger(UserReportsServiceImpl.class);

    public UserReportsServiceImpl(UserReportsDao userReportsDao, UserAnswerService userAnswerService,
            UserThreadService userThreadService, UserArticleService userArticleService,
            UserService userService) {
        this.userReportsDao = userReportsDao;

        this.userService = userService;
        this.userAnswerService = userAnswerService;
        this.userThreadService = userThreadService;
        this.userArticleService = userArticleService;
    }

    @Override
    @Transactional
    public UserThreadReport reportUserThread(final User user, final UserThread reportedThread,
            final String reportReason) {
        LOGGER.debug("Creating report by user {} to {}", user, reportedThread);
        UserThreadReport r = userReportsDao.reportUserThread(user, reportedThread, reportReason);
        LOGGER.info("Reported thread {}", r.getId());
        return r;
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThreadReport> getThreadReportsToUserPaginated(final User user, final int start,
            final int limit) {
        LOGGER.debug("Searching for all thread reports for user {}.", user);
        return userReportsDao.getThreadReportsToUserPaginated(user, start, limit);
    }

    @Override
    @Transactional(readOnly = true)
    public UserThreadReport getThreadReportById(final long reportId) {
        LOGGER.debug("Searching for thread report with id {}", reportId);
        return userReportsDao.findThreadReport(reportId);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThreadReport> getOpenThreadReportsPaginated(final int start, final int limit) {
        LOGGER.debug("Searching for all open thread reports.");
        return userReportsDao.getOpenThreadReportsPaginated(start, limit);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThreadReport> getApprovedThreadReportsPaginated(final int start, final int limit) {
        LOGGER.debug("Searching for all approved thread reports.");
        return userReportsDao.getApprovedThreadReportsPaginated(start, limit);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThreadReport> getRejectedThreadReportsPaginated(final int start, final int limit) {
        LOGGER.debug("Searching for all rejected thread reports.");
        return userReportsDao.getRejectedThreadReportsPaginated(start, limit);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThreadReport> getAllThreadReportsPaginated(final int start, final int limit) {
        LOGGER.debug("Searching for all thread reports.");
        return userReportsDao.getAllThreadReportsPaginated(start, limit);
    }

    @Override
    @Transactional
    public UserAnswerReport reportUserAnswer(final User user, final UserAnswer reportedAnswer,
            final String reportReason) {
        LOGGER.debug("Creating report by user {} to {}", user, reportedAnswer);
        UserAnswerReport r = userReportsDao.reportUserAnswer(user, reportedAnswer, reportReason);
        LOGGER.info("Reported answer {}", r.getId());
        return r;
    }

    @Override
    @Transactional(readOnly = true)
    public UserAnswerReport getAnswerReportById(final long id) {
        LOGGER.debug("Searching for answer report with id {}", id);
        return userReportsDao.findAnswerReport(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserAnswerReport> getAnswerReportsToUserPaginated(final User user, final int start,
            final int limit) {
        LOGGER.debug("Searching for all answer reports with user {}.", user.getId());
        return userReportsDao.getAnswerReportsToUserPaginated(user, start, limit);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserAnswerReport> getOpenAnswerReportsPaginated(final int start, final int limit) {
        LOGGER.debug("Searching for all open answer reports.");
        return userReportsDao.getOpenAnswerReportsPaginated(start, limit);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserAnswerReport> getApprovedAnswerReportsPaginated(final int start, final int limit) {
        LOGGER.debug("Searching for all approved answer reports.");
        return userReportsDao.getApprovedAnswerReportsPaginated(start, limit);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserAnswerReport> getRejectedAnswerReportsPaginated(final int start, final int limit) {
        LOGGER.debug("Searching for all rejected answer reports.");
        return userReportsDao.getRejectedAnswerReportsPaginated(start, limit);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserAnswerReport> getAllAnswerReportsPaginated(final int start, final int limit) {
        LOGGER.debug("Searching for all answer reports.");
        return userReportsDao.getAllAnswerReportsPaginated(start, limit);
    }

    @Override
    @Transactional
    public UserArticleReport report(final User user, final UserArticle article, final String reason) {
        LOGGER.debug("Reporting article {} for user {}", article, user);
        final UserArticleReport uar = userReportsDao.report(user, article, reason);
        LOGGER.info("Reported article {} with id {}", article.getId(), uar.getId());
        return uar;
    }

    /**
     * Set an AnswerReport's status.
     *
     * @param userAnswerReport AnswerReport to set the status for.
     * @param status           Status for the report to be set to.
     */
    private void setReportStatus(UserAnswerReport userAnswerReport, ReportStatus status) {
        try {
            LOGGER.debug("Setting answer report {} status to {}", userAnswerReport, status);
            userReportsDao.setReportStatus(userAnswerReport, status);
            LOGGER.info("Set report {} to user {}", userAnswerReport.getId(), status);
        } catch (InvalidEntryException e) {
            LOGGER.error("Invalid report status", e);
            throw new IllegalArgumentException("Invalid report status");
        }
    }

    @Override
    @Transactional
    public void acceptAndHideUserAnswerReport(final UserAnswerReport userAnswerReport) {
        setReportStatus(userAnswerReport, ReportStatus.Type.APPROVED.get());
        userAnswerService.hideAnswer(userAnswerReport.getReportedAnswer());
    }

    @Override
    @Transactional
    public void acceptHideAndBlockUserAnswerReport(final UserAnswerReport userAnswerReport) {
        setReportStatus(userAnswerReport, ReportStatus.Type.APPROVED.get());
        userAnswerService.hideAnswer(userAnswerReport.getReportedAnswer());
        userService.blockUser(userAnswerReport.getReportedAnswer().getUser());
    }

    @Override
    @Transactional
    public void rejectUserAnswerReport(final UserAnswerReport userAnswerReport) {
        setReportStatus(userAnswerReport, ReportStatus.Type.REJECTED.get());
    }

    @Override
    @Transactional
    public void rejectAndUnhideUserAnswerReport(final UserAnswerReport userAnswerReport) {
        setReportStatus(userAnswerReport, ReportStatus.Type.REJECTED.get());
        userAnswerService.unhideAnswer(userAnswerReport.getReportedAnswer());
    }

    /**
     * Set a ThreadReport's status.
     *
     * @param userThreadReport ThreadReport to set the status for.
     * @param status           Status for the report to be set to.
     */
    private void setReportStatus(UserThreadReport userThreadReport, ReportStatus status) {
        try {
            LOGGER.debug("Setting thread report {} status to {}", userThreadReport, status);
            userReportsDao.setReportStatus(userThreadReport, status);
            LOGGER.info("Set report {} to user {}", userThreadReport.getId(), status);
        } catch (InvalidEntryException e) {
            LOGGER.error("Invalid report status", e);
            throw new IllegalArgumentException("Invalid report status");
        }
    }

    @Override
    @Transactional
    public void acceptAndHideUserThreadReport(final UserThreadReport userThreadReport) {
        setReportStatus(userThreadReport, ReportStatus.Type.APPROVED.get());
        userThreadService.hideThread(userThreadReport.getReportedThread());
    }

    @Override
    @Transactional
    public void acceptHideAndBlockUserThreadReport(final UserThreadReport userThreadReport) {
        setReportStatus(userThreadReport, ReportStatus.Type.APPROVED.get());
        userThreadService.hideThread(userThreadReport.getReportedThread());
        userService.blockUser(userThreadReport.getReportedThread().getUser());
    }

    @Override
    @Transactional
    public void rejectUserThreadReport(final UserThreadReport userThreadReport) {
        setReportStatus(userThreadReport, ReportStatus.Type.REJECTED.get());
    }

    @Override
    @Transactional
    public void rejectAndUnhideUserThreadReport(final UserThreadReport userThreadReport) {
        setReportStatus(userThreadReport, ReportStatus.Type.REJECTED.get());
        userThreadService.unhideThread(userThreadReport.getReportedThread());
    }

    /**
     * Set an ArticleReport's status.
     *
     * @param userArticleReport ArticleReport to set the status for.
     * @param status            Status for the report to be set to.
     */
    private void setReportStatus(UserArticleReport userArticleReport, ReportStatus status) {
        try {
            LOGGER.debug("Setting article report {} status to {}", userArticleReport, status);
            userReportsDao.setReportStatus(userArticleReport, status);
            LOGGER.info("Set report {} to user {}", userArticleReport.getId(), status);
        } catch (InvalidEntryException e) {
            LOGGER.error("Invalid report status", e);
            throw new IllegalArgumentException("Invalid report status");
        }
    }

    @Override
    @Transactional
    public void acceptAndHideUserArticleReport(final UserArticleReport userArticleReport) {
        setReportStatus(userArticleReport, ReportStatus.Type.APPROVED.get());
        userArticleService.hide(userArticleReport.getReportedArticle());
    }

    @Override
    @Transactional
    public void acceptHideAndBlockUserArticleReport(final UserArticleReport userArticleReport) {
        setReportStatus(userArticleReport, ReportStatus.Type.APPROVED.get());
        userArticleService.hide(userArticleReport.getReportedArticle());
        userService.blockUser(userArticleReport.getReportedArticle().getUser());
    }

    @Override
    @Transactional
    public void rejectUserArticleReport(final UserArticleReport userArticleReport) {
        setReportStatus(userArticleReport, ReportStatus.Type.REJECTED.get());
    }

    @Override
    @Transactional
    public void rejectAndUnhideUserArticleReport(final UserArticleReport userArticleReport) {
        setReportStatus(userArticleReport, ReportStatus.Type.REJECTED.get());
        userArticleService.unhide(userArticleReport.getReportedArticle());
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserArticleReport> getOpenArticleReportsPaginated(final int start, final int limit) {
        LOGGER.debug("Searching for all open article reports.");
        return userReportsDao.getOpenArticleReportsPaginated(start, limit);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserArticleReport> getApprovedArticleReportsPaginated(final int start, final int limit) {
        LOGGER.debug("Searching for all approved article reports.");
        return userReportsDao.getApprovedArticleReportsPaginated(start, limit);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserArticleReport> getRejectedArticleReportsPaginated(final int start, final int limit) {
        LOGGER.debug("Searching for all rejected article reports.");
        return userReportsDao.getRejectedArticleReportsPaginated(start, limit);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserArticleReport> getAllArticleReportsPaginated(final int start, final int limit) {
        LOGGER.debug("Searching for all article reports.");
        return userReportsDao.getAllArticleReportsPaginated(start, limit);
    }

    @Override
    @Transactional(readOnly = true)
    public UserArticleReport getArticleReportById(final long articleId) {
        LOGGER.debug("Searching for article report with id {}", articleId);
        return userReportsDao.findArticleReport(articleId);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserArticleReport> getArticleReportsToUserPaginated(final User user, final int start,
            final int limit) {
        LOGGER.debug("Searching for all article reports with user {}.", user.getId());
        return userReportsDao.getArticleReportsToUserPaginated(user, start, limit);
    }

    @Override
    @Transactional
    public void approve(UserThreadReport report) {
        LOGGER.debug("Approving thread report {}", report);
        setReportStatus(report, ReportStatus.Type.APPROVED.get());
    }

    @Override
    @Transactional
    public void approve(UserAnswerReport report) {
        LOGGER.debug("Approving answer report {}", report);
        setReportStatus(report, ReportStatus.Type.APPROVED.get());
    }

    @Override
    @Transactional
    public void approve(UserArticleReport report) {
        LOGGER.debug("Approving article report {}", report);
        setReportStatus(report, ReportStatus.Type.APPROVED.get());
    }

    @Override
    @Transactional
    public void reject(UserThreadReport report) {
        LOGGER.debug("Rejecting thread report {}", report);
        setReportStatus(report, ReportStatus.Type.REJECTED.get());
    }

    @Override
    @Transactional
    public void reject(UserAnswerReport report) {
        LOGGER.debug("Rejecting answer report {}", report);
        setReportStatus(report, ReportStatus.Type.REJECTED.get());
    }

    @Override
    @Transactional
    public void reject(UserArticleReport report) {
        LOGGER.debug("Rejecting article report {}", report);
        setReportStatus(report, ReportStatus.Type.REJECTED.get());
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThreadReport> getThreadReportsPaginated(final String status, final int start,
            final int limit) {
        return switch (status.toUpperCase()) {
            case "OPEN" -> getOpenThreadReportsPaginated(start, limit);
            case "APPROVED" -> getApprovedThreadReportsPaginated(start, limit);
            case "REJECTED" -> getRejectedThreadReportsPaginated(start, limit);
            default -> getAllThreadReportsPaginated(start, limit);
        };
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserAnswerReport> getAnswerReportsPaginated(final String status, final int start,
            final int limit) {
        return switch (status.toUpperCase()) {
            case "OPEN" -> getOpenAnswerReportsPaginated(start, limit);
            case "APPROVED" -> getApprovedAnswerReportsPaginated(start, limit);
            case "REJECTED" -> getRejectedAnswerReportsPaginated(start, limit);
            default -> getAllAnswerReportsPaginated(start, limit);
        };
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserArticleReport> getArticleReportsPaginated(final String status, final int start,
            final int limit) {
        return switch (status.toUpperCase()) {
            case "OPEN" -> getOpenArticleReportsPaginated(start, limit);
            case "APPROVED" -> getApprovedArticleReportsPaginated(start, limit);
            case "REJECTED" -> getRejectedArticleReportsPaginated(start, limit);
            default -> getAllArticleReportsPaginated(start, limit);
        };
    }

    @Override
    @Transactional(readOnly = true)
    public UserThreadReport getThreadReportByIdOrThrow(final long id) {
        final UserThreadReport report = getThreadReportById(id);
        if (report == null) {
            throw new NotFoundException("Report");
        }
        return report;
    }

    @Override
    @Transactional(readOnly = true)
    public UserAnswerReport getAnswerReportByIdOrThrow(final long id) {
        final UserAnswerReport report = getAnswerReportById(id);
        if (report == null) {
            throw new NotFoundException("Report");
        }
        return report;
    }

    @Override
    @Transactional(readOnly = true)
    public UserArticleReport getArticleReportByIdOrThrow(final long id) {
        final UserArticleReport report = getArticleReportById(id);
        if (report == null) {
            throw new NotFoundException("Report");
        }
        return report;
    }

    @Override
    @Transactional
    public void changeStatus(final UserThreadReport report, final String status) {
        switch (status.toUpperCase()) {
            case "APPROVED" -> approve(report);
            case "REJECTED" -> reject(report);
            default -> throw new IllegalArgumentException("Invalid status");
        }
    }

    @Override
    @Transactional
    public void changeStatus(final UserAnswerReport report, final String status) {
        switch (status.toUpperCase()) {
            case "APPROVED" -> approve(report);
            case "REJECTED" -> reject(report);
            default -> throw new IllegalArgumentException("Invalid status");
        }
    }

    @Override
    @Transactional
    public void changeStatus(final UserArticleReport report, final String status) {
        switch (status.toUpperCase()) {
            case "APPROVED" -> approve(report);
            case "REJECTED" -> reject(report);
            default -> throw new IllegalArgumentException("Invalid status");
        }
    }

    @Override
    @Transactional
    public UserThreadReport reportThreadById(final User user, final long threadId, final String reason) {
        final UserThread thread = userThreadService.findById(threadId);
        if (thread == null) {
            throw new NotFoundException("Thread");
        }
        return reportUserThread(user, thread, reason);
    }

    @Override
    @Transactional
    public UserAnswerReport reportAnswerById(final User user, final long answerId, final String reason) {
        final UserAnswer answer = userAnswerService.findById(answerId);
        if (answer == null) {
            throw new NotFoundException("Answer");
        }
        return reportUserAnswer(user, answer, reason);
    }

    @Override
    @Transactional
    public UserArticleReport reportArticleById(final User user, final long articleId, final String reason) {
        final UserArticle article = userArticleService.find(articleId);
        if (article == null) {
            throw new NotFoundException("Article");
        }
        return report(user, article, reason);
    }
}
