package ar.edu.itba.paw.services;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.exceptions.UserAlreadyRepliedException;
import ar.edu.itba.paw.models.exceptions.UserAlreadyVotedException;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;
import ar.edu.itba.paw.persistence.UserAnswerDao;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;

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
    public UserAnswer create(final UserWithoutRoles user, final UserThread thread,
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

            final String templateName = "responseEmailTemplate";
            emailService.sendSimpleMessageTemplate(
                    thread.getUser().getEmail(),
                    "A thread you own has been replied to!",
                    Map.of(
                            "thread_name", thread.getTitle(),
                            "answer_body", answer,
                            "url", getThreadUrl(thread.getId())),
                    templateName);
        } catch (InvalidEntryException e) {
            // TODO: If an Image isn't found in the DB, it throws the same error
            LOGGER.warn("User already replied this thread", e);
            throw new UserAlreadyRepliedException("User already replied this thread", e);
        }

        LOGGER.info("Created answer with id {}", ua.getId());
        return ua;
    }

    @Override
    @Transactional
    public UserAnswer create(final UserWithoutRoles user, final UserThread thread, final UserAnswer answer ,final String answerBody,
                             final List<byte[]> attachments) {
        LOGGER.debug("Creating answer for user {} in answer {}", user, answer);

        if (answerBody.isBlank()) {
            throw new IllegalArgumentException("Answer cannot be empty");
        }

        LOGGER.debug("Creating images in DAO for answer");
        List<Image> images = attachments.stream().map(imageService::create).toList();

        final UserAnswer ua;
        try {
            ua = userAnswerDao.create(user, thread, answer, answerBody, images);
            LOGGER.debug("New answer {}", ua);

            final String templateName = "responseEmailTemplate";
            emailService.sendSimpleMessageTemplate(
                    thread.getUser().getEmail(),
                    "A thread you own has been replied to!",
                    Map.of(
                            "thread_name", thread.getTitle(),
                            "answer_body", answer,
                            "url", getThreadUrl(thread.getId())),
                    templateName);
        } catch (InvalidEntryException e) {
            // TODO: If an Image isn't found in the DB, it throws the same error
            LOGGER.warn("User already replied this thread", e);
            throw new UserAlreadyRepliedException("User already replied this thread", e);
        }

        LOGGER.info("Created answer with id {}", ua.getId());
        return ua;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UserAnswer> findById(final long id) {
        LOGGER.debug("Searching for answer with id {}", id);
        return userAnswerDao.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserAnswer> findByThreadPaginated(final UserThread thread, final int pageNum,
                                                        final int pageSize) {
        LOGGER.debug("Searching for answers of thread {}", thread);
        return userAnswerDao.findByThreadIdPaginated(thread.getId(), pageNum, pageSize);
    }

    @Override
    @Transactional
    public void upVote(final UserWithoutRoles user, final UserAnswer answer) {
        try {
            LOGGER.debug("User {} upvoting answer {}", user, answer);
            userAnswerDao.upVote(user.getId(), answer.getId());
            LOGGER.info("User {} upvoted answer {}", user.getId(), answer.getId());
        } catch (InvalidEntryException e) {
            LOGGER.warn("User has already voted this answer", e);
            throw new UserAlreadyVotedException("User has already voted this answer.");
        }
    }

    @Override
    @Transactional
    public void removeVote(final UserWithoutRoles user, final UserAnswer answer) {
        userAnswerDao.removeVote(user.getId(), answer.getId());
        LOGGER.info("User {} removed vote from answer {}", user.getId(), answer.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasReplied(final UserThread thread, final UserWithoutRoles user) {
        LOGGER.debug("Checking if user {} has replied to thread {}", user, thread);
        return userAnswerDao.hasReplied(thread.getId(), user.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasVoted(final UserAnswer answer, final UserWithoutRoles user) {
        LOGGER.debug("Checking if user {} has voted answer {}", user, answer);
        return userAnswerDao.hasVoted(answer.getId(), user.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserAnswer> getUpvotedAnswersPaginated(final UserWithoutRoles user, UserThread thread,
                                                             final int pageNum, final int pageSize) {
        LOGGER.debug("Getting upvoted answers of user {} in thread {}", user, thread);
        return userAnswerDao.getUpvotedAnswersPaginated(user.getId(), thread.getId(), pageNum, pageSize);
    }

    @Override
    @Transactional
    public UserAnswerReport reportUserAnswer(final UserWithoutRoles user, final UserAnswer reportedAnswer,
                                             final String reportReason) {
        LOGGER.debug("Creating report by user {} to {}", user, reportedAnswer);
        UserAnswerReport r = userAnswerDao.reportUserAnswer(user, reportedAnswer, reportReason);
        LOGGER.info("Reported answer {}", r.getId());
        return r;
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserAnswerReport> getAnswerReports(final long pageNum, final long pageSize) {
        LOGGER.debug("Searching for all answer reports.");
        return userAnswerDao.getAnswerReports(pageNum, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UserAnswerReport> getAnswerReportById(final long id) {
        LOGGER.debug("Searching for answer report with id {}", id);
        return userAnswerDao.getAnswerReportById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserAnswerReport> getAnswerReportsToUserIdPaginated(final long userId, final int pageNum,
                                                                          final int pageSize) {
        LOGGER.debug("Searching for all answer reports with user {}.", userId);
        return userAnswerDao.getAnswerReportsToUserIdPaginated(userId, pageNum, pageSize);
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
    public void hideAnswerById(final long answerId) {
        try {
            userAnswerDao.hideAnswerById(answerId);
            LOGGER.info("Hid answer with id {}", answerId);
        } catch (InvalidEntryException e) {
            LOGGER.warn("Answer is already hidden", e);
            throw new IllegalArgumentException("Answer is already hidden.", e);
        }
    }

    @Override
    @Transactional
    public void unhideAnswerById(final long answerId) {
        userAnswerDao.unhideAnswerById(answerId);
        LOGGER.info("Unhid answer with id {}", answerId);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserAnswer> findByThreadIdPaginatedCreatedAtAsc(final UserThread thread, final int pageNum, final int pageSize) {
        LOGGER.debug("Searching for answers of thread {} > order createdAt ASC", thread);
        return userAnswerDao.findByThreadIdPaginatedCreatedAtAsc(thread.getId(), pageNum, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserAnswer> findByThreadIdPaginatedCreatedAtDesc(final UserThread thread, final int pageNum, final int pageSize) {
        LOGGER.debug("Searching for answers of thread {} > order createdAt DESC", thread);
        return userAnswerDao.findByThreadIdPaginatedCreatedAtDesc(thread.getId(), pageNum, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserAnswer> findByThreadIdPaginatedVotesAsc(final UserThread thread, final int pageNum, final int pageSize) {
        LOGGER.debug("Searching for answers of thread {} > order votes ASC", thread);
        return userAnswerDao.findByThreadIdPaginatedVotesAsc(thread.getId(), pageNum, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserAnswer> findByThreadIdPaginatedVotesDesc(final UserThread thread, final int pageNum, final int pageSize) {
        LOGGER.debug("Searching for answers of thread {} > order votes DESC", thread);
        return userAnswerDao.findByThreadIdPaginatedVotesDesc(thread.getId(), pageNum, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserAnswer> findByAnswerIdPaginated(final UserAnswer answer, final int pageNum, final int pageSize){
        LOGGER.debug("Searching for answers of answer {}", answer);
        return userAnswerDao.findByAnswerIdPaginated(answer.getId(), pageNum, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserAnswerReport> getOpenAnswerReportsPaginated(final long pageNum, final long pageSize){
        LOGGER.debug("Searching for all open answer reports.");
        return userAnswerDao.getOpenAnswerReportsPaginated(pageNum, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserAnswerReport> getApprovedAnswerReportsPaginated(final long pageNum, final long pageSize){
        LOGGER.debug("Searching for all approved answer reports.");
        return userAnswerDao.getApprovedAnswerReportsPaginated(pageNum, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserAnswerReport> getRejectedAnswerReportsPaginated(final long pageNum, final long pageSize){
        LOGGER.debug("Searching for all rejected answer reports.");
        return userAnswerDao.getRejectedAnswerReportsPaginated(pageNum, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserAnswerReport> getAllAnswerReportsPaginated(final long pageNum, final long pageSize){
        LOGGER.debug("Searching for all answer reports.");
        return userAnswerDao.getAllAnswerReportsPaginated(pageNum, pageSize);
    }

    private String getThreadUrl(final long id) {
        return String.format("http://pawserver.it.itba.edu.ar/paw-2024b-08/thread/%d", id);
    }
}
