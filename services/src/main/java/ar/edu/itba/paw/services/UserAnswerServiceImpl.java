package ar.edu.itba.paw.services;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.exceptions.NotFoundException;
import ar.edu.itba.paw.models.exceptions.UserAlreadyVotedException;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;
import ar.edu.itba.paw.persistence.UserAnswerDao;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

@Service
public class UserAnswerServiceImpl implements UserAnswerService {
    private final UserAnswerDao userAnswerDao;

    private final ImageService imageService;
    private final EmailService emailService;

    private final static Logger LOGGER = LoggerFactory.getLogger(UserAnswerServiceImpl.class);

    public UserAnswerServiceImpl(UserAnswerDao userAnswerDao, ImageService imageService, EmailService emailService) {
        this.userAnswerDao = userAnswerDao;

        this.imageService = imageService;
        this.emailService = emailService;
    }

    @Override
    @Transactional
    public UserAnswer create(final User user, final UserThread thread,
            final String answer, final List<byte[]> attachments) {
        LOGGER.debug("Creating answer for user {} in thread {}", user, thread);

        if (answer.isBlank()) {
            throw new IllegalArgumentException("Answer cannot be empty");
        }

        LOGGER.debug("Creating images in DAO for answer");
        List<Image> images = attachments.stream().map(imageService::create).toList();

        final UserAnswer ua;
        try {
            ua = userAnswerDao.create(user, thread, answer, images);
            LOGGER.debug("New answer {}", ua);
            this.upVote(user, ua);

            if(!Objects.equals(thread.getUser(), user))
                emailService.sendReplyNotification(thread, ua, Locale.forLanguageTag(thread.getUser().getLanguage().toString()));
        } catch (InvalidEntryException e) {
            LOGGER.warn("User or thread or image not found", e);
            throw new NotFoundException("User or Thread or Image", e);
        }

        LOGGER.info("Created answer with id {}", ua.getId());
        return ua;
    }

    @Override
    @Transactional
    public UserAnswer create(final User user, final UserAnswer answer, final String answerBody,
            final List<byte[]> attachments) {
        LOGGER.debug("Creating answer for user {} in answer {}", user, answer);

        if (answerBody.isBlank()) {
            throw new IllegalArgumentException("Answer cannot be empty");
        }

        LOGGER.debug("Creating images in DAO for answer");
        List<Image> images = attachments.stream().map(imageService::create).toList();

        final UserAnswer ua;
        try {
            ua = userAnswerDao.create(user, answer, answerBody, images);
            LOGGER.debug("New answer {}", ua);
            this.upVote(user, ua);
            if(!Objects.equals(ua.getThread().getUser(), user)) {
                emailService.sendReplyNotification(ua.getThread(), ua, Locale.forLanguageTag(answer.getThread().getUser().getLanguage().toString()));
                emailService.sendAnswerReplyNotification(answer, ua, Locale.forLanguageTag(answer.getUser().getLanguage().toString()));
            }
        } catch (InvalidEntryException e) {
            LOGGER.warn("User or answer or image not found", e);
            throw new NotFoundException("User or Answer or Image", e);
        }

        LOGGER.info("Created answer with id {}", ua.getId());
        return ua;
    }

    @Override
    @Transactional(readOnly = true)
    public UserAnswer findById(final long id) {
        LOGGER.debug("Searching for answer with id {}", id);
        return userAnswerDao.find(id);
    }

    @Override
    @Transactional
    public void upVote(final User user, final UserAnswer answer) {
        try {
            LOGGER.debug("User {} upvoting answer {}", user, answer);
            userAnswerDao.upvote(user, answer);
            LOGGER.info("User {} upvoted answer {}", user.getId(), answer.getId());
        } catch (InvalidEntryException e) {
            LOGGER.warn("User has already voted this answer", e);
            throw new UserAlreadyVotedException("User has already voted this answer.");
        }
    }

    @Override
    @Transactional
    public void removeVote(final User user, final UserAnswer answer) {
        userAnswerDao.removeVote(user, answer);
        LOGGER.info("User {} removed vote from answer {}", user.getId(), answer.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasReplied(final UserThread thread, final User user) {
        LOGGER.debug("Checking if user {} has replied to thread {}", user, thread);
        return userAnswerDao.hasReplied(user, thread);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasVoted(final UserAnswer answer, final User user) {
        LOGGER.debug("Checking if user {} has voted answer {}", user, answer);
        return userAnswerDao.hasVoted(user, answer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Long> getUpvotedAnswersIds(final User user, final UserThread thread) {
        LOGGER.debug("Getting upvoted answers ids of user {} in thread {}", user, thread);
        return userAnswerDao.getUpvotedAnswersIds(user, thread);
    }

    @Override
    @Transactional
    public UserAnswerReport reportUserAnswer(final User user, final UserAnswer reportedAnswer,
            final String reportReason) {
        LOGGER.debug("Creating report by user {} to {}", user, reportedAnswer);
        UserAnswerReport r = userAnswerDao.reportUserAnswer(user, reportedAnswer, reportReason);
        LOGGER.info("Reported answer {}", r.getId());
        return r;
    }

    @Override
    @Transactional(readOnly = true)
    public UserAnswerReport getAnswerReportById(final long id) {
        LOGGER.debug("Searching for answer report with id {}", id);
        return userAnswerDao.findAnswerReport(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserAnswerReport> getAnswerReportsToUserPaginated(final User user, final int pageNum,
            final int pageSize) {
        LOGGER.debug("Searching for all answer reports with user {}.", user.getId());
        return userAnswerDao.getAnswerReportsToUserPaginated(user, pageNum, pageSize);
    }

    @Override
    @Transactional
    public void setReportStatus(UserAnswerReport userAnswerReport, ReportStatus status) {
        try {
            LOGGER.debug("Setting answer report {} status to {}", userAnswerReport, status);
            userAnswerDao.setReportStatus(userAnswerReport, status);
            LOGGER.info("Set report {} to user {}", userAnswerReport.getId(), status);
        } catch (InvalidEntryException e) {
            LOGGER.error("Invalid report status", e);
            throw new IllegalArgumentException("Invalid report status");
        }
    }

    @Override
    @Transactional
    public void hideAnswer(final UserAnswer answer) {
        try {
            userAnswerDao.hideAnswer(answer);
            LOGGER.info("Hid answer with id {}", answer.getId());
        } catch (InvalidEntryException e) {
            LOGGER.warn("Answer is already hidden", e);
            throw new IllegalArgumentException("Answer is already hidden.", e);
        }
    }

    @Override
    @Transactional
    public void unhideAnswer(final UserAnswer answer) {
        userAnswerDao.unhideAnswer(answer);
        LOGGER.info("Unhid answer with id {}", answer.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserAnswer> findByThreadPaginatedCreatedAtAsc(final UserThread thread, final int pageNum,
            final int pageSize) {
        LOGGER.debug("Searching for answers of thread {} > order createdAt ASC", thread);
        return userAnswerDao.findByThreadPaginatedCreatedAtAsc(thread, pageNum, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserAnswer> findByThreadPaginatedCreatedAtDesc(final UserThread thread, final int pageNum,
            final int pageSize) {
        LOGGER.debug("Searching for answers of thread {} > order createdAt DESC", thread);
        return userAnswerDao.findByThreadPaginatedCreatedAtDesc(thread, pageNum, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserAnswer> findByThreadPaginatedVotesAsc(final UserThread thread, final int pageNum,
            final int pageSize) {
        LOGGER.debug("Searching for answers of thread {} > order votes ASC", thread);
        return userAnswerDao.findByThreadPaginatedVotesAsc(thread, pageNum, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserAnswer> findByThreadPaginatedVotesDesc(final UserThread thread, final int pageNum,
            final int pageSize) {
        LOGGER.debug("Searching for answers of thread {} > order votes DESC", thread);
        return userAnswerDao.findByThreadPaginatedVotesDesc(thread, pageNum, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserAnswer> findByAnswerPaginated(final UserAnswer answer, final int pageNum,
            final int pageSize) {
        LOGGER.debug("Searching for answers of answer {}", answer);
        return userAnswerDao.findByAnswerPaginated(answer, pageNum, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserAnswerReport> getOpenAnswerReportsPaginated(final int pageNum, final int pageSize) {
        LOGGER.debug("Searching for all open answer reports.");
        return userAnswerDao.getOpenAnswerReportsPaginated(pageNum, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserAnswerReport> getApprovedAnswerReportsPaginated(final int pageNum, final int pageSize) {
        LOGGER.debug("Searching for all approved answer reports.");
        return userAnswerDao.getApprovedAnswerReportsPaginated(pageNum, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserAnswerReport> getRejectedAnswerReportsPaginated(final int pageNum, final int pageSize) {
        LOGGER.debug("Searching for all rejected answer reports.");
        return userAnswerDao.getRejectedAnswerReportsPaginated(pageNum, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserAnswerReport> getAllAnswerReportsPaginated(final int pageNum, final int pageSize) {
        LOGGER.debug("Searching for all answer reports.");
        return userAnswerDao.getAllAnswerReportsPaginated(pageNum, pageSize);
    }
}
