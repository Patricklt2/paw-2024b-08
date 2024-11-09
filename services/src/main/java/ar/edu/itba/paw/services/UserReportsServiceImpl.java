package ar.edu.itba.paw.services;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;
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

    private final static Logger LOGGER = LoggerFactory.getLogger(UserReportsServiceImpl.class);

    public UserReportsServiceImpl(UserReportsDao userReportsDao, UserAnswerService userAnswerService,
                                  UserThreadService userThreadService, UserArticleService userArticleService) {
        this.userReportsDao = userReportsDao;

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
    public Pagination<UserThreadReport> getThreadReportsToUserPaginated(final User user, final int pageNum,
                                                                        final int pageSize) {
        LOGGER.debug("Searching for all thread reports for user {}.", user);
        return userReportsDao.getThreadReportsToUserPaginated(user, pageNum, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public UserThreadReport getThreadReportById(final long reportId) {
        LOGGER.debug("Searching for thread report with id {}", reportId);
        return userReportsDao.findThreadReport(reportId);
    }

    @Override
    @Transactional
    public void setReportStatus(UserThreadReport userThreadReport, ReportStatus status) {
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
    @Transactional(readOnly = true)
    public Pagination<UserThreadReport> getOpenThreadReportsPaginated(final int pageNum, final int pageSize) {
        LOGGER.debug("Searching for all open thread reports.");
        return userReportsDao.getOpenThreadReportsPaginated(pageNum, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThreadReport> getApprovedThreadReportsPaginated(final int pageNum, final int pageSize) {
        LOGGER.debug("Searching for all approved thread reports.");
        return userReportsDao.getApprovedThreadReportsPaginated(pageNum, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThreadReport> getRejectedThreadReportsPaginated(final int pageNum, final int pageSize) {
        LOGGER.debug("Searching for all rejected thread reports.");
        return userReportsDao.getRejectedThreadReportsPaginated(pageNum, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserThreadReport> getAllThreadReportsPaginated(final int pageNum, final int pageSize) {
        LOGGER.debug("Searching for all thread reports.");
        return userReportsDao.getAllThreadReportsPaginated(pageNum, pageSize);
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
    public Pagination<UserAnswerReport> getAnswerReportsToUserPaginated(final User user, final int pageNum,
                                                                        final int pageSize) {
        LOGGER.debug("Searching for all answer reports with user {}.", user.getId());
        return userReportsDao.getAnswerReportsToUserPaginated(user, pageNum, pageSize);
    }

    @Override
    @Transactional
    public void setReportStatus(UserAnswerReport userAnswerReport, ReportStatus status) {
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
    @Transactional(readOnly = true)
    public Pagination<UserAnswerReport> getOpenAnswerReportsPaginated(final int pageNum, final int pageSize) {
        LOGGER.debug("Searching for all open answer reports.");
        return userReportsDao.getOpenAnswerReportsPaginated(pageNum, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserAnswerReport> getApprovedAnswerReportsPaginated(final int pageNum, final int pageSize) {
        LOGGER.debug("Searching for all approved answer reports.");
        return userReportsDao.getApprovedAnswerReportsPaginated(pageNum, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserAnswerReport> getRejectedAnswerReportsPaginated(final int pageNum, final int pageSize) {
        LOGGER.debug("Searching for all rejected answer reports.");
        return userReportsDao.getRejectedAnswerReportsPaginated(pageNum, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserAnswerReport> getAllAnswerReportsPaginated(final int pageNum, final int pageSize) {
        LOGGER.debug("Searching for all answer reports.");
        return userReportsDao.getAllAnswerReportsPaginated(pageNum, pageSize);
    }

    @Override
    @Transactional
    public UserArticleReport report(final User user, final UserArticle article, final String reason) {
        LOGGER.debug("Reporting article {} for user {}", article, user);
        final UserArticleReport uar = userReportsDao.report(user, article, reason);
        LOGGER.info("Reported article {} with id {}", article.getId(), uar.getId());
        return uar;
    }
}
