package ar.edu.itba.paw.services;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.exceptions.NotFoundException;
import ar.edu.itba.paw.models.exceptions.UserAlreadyVotedException;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;
import ar.edu.itba.paw.persistence.UserAnswerDao;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
    private final UserThreadService userThreadService;

    private final static Logger LOGGER = LoggerFactory.getLogger(UserAnswerServiceImpl.class);

    public UserAnswerServiceImpl(UserAnswerDao userAnswerDao, ImageService imageService, EmailService emailService,
            UserThreadService userThreadService) {
        this.userAnswerDao = userAnswerDao;

        this.imageService = imageService;
        this.emailService = emailService;
        this.userThreadService = userThreadService;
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

            if (!Objects.equals(thread.getUser(), user))
                emailService.sendReplyNotification(thread, ua,
                        Locale.forLanguageTag(thread.getUser().getLanguage().toString()));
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

            if (!Objects.equals(answer.getUser(), user))
                emailService.sendAnswerReplyNotification(answer, ua,
                        Locale.forLanguageTag(answer.getUser().getLanguage().toString()));
        } catch (InvalidEntryException e) {
            LOGGER.warn("User or answer or image not found", e);
            throw new NotFoundException("User or Answer or Image", e);
        }

        LOGGER.info("Created answer with id {}", ua.getId());
        return ua;
    }

    @Override
    @Transactional
    public UserAnswer createReplyToThread(final User user, final long threadId, final String body,
            final List<byte[]> attachments) {
        return create(user, userThreadService.getVisibleById(threadId), body, attachments);
    }

    @Override
    @Transactional
    public UserAnswer createReplyToAnswer(final User user, final long answerId, final String body,
            final List<byte[]> attachments) {
        return create(user, getVisibleById(answerId), body, attachments);
    }

    @Override
    @Transactional(readOnly = true)
    public UserAnswer findById(final long id) {
        LOGGER.debug("Searching for answer with id {}", id);
        return userAnswerDao.find(id);
    }

    @Override
    @Transactional(readOnly = true)
    public UserAnswer getById(final long id) {
        final UserAnswer answer = findById(id);
        if (answer == null) {
            throw new NotFoundException("Answer");
        }
        return answer;
    }

    @Override
    @Transactional(readOnly = true)
    public UserAnswer getVisibleById(final long id) {
        return requireVisible(findById(id));
    }

    /**
     * @param answer The answer to check.
     * @return The answer if present and visible.
     * @throws NotFoundException If the answer is {@code null} or hidden.
     */
    private UserAnswer requireVisible(final UserAnswer answer) {
        if (answer == null || answer.isHidden()) {
            throw new NotFoundException("Answer");
        }
        return answer;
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
    @Transactional
    public void setUpvoted(final User user, final UserAnswer answer, final boolean upvoted) {
        if (upvoted && !hasVoted(answer, user)) {
            upVote(user, answer);
        } else if (!upvoted && hasVoted(answer, user)) {
            removeVote(user, answer);
        }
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
    public Pagination<UserAnswer> findByThreadPaginated(final UserThread thread, final int start, final int limit,
            final String order) {
        return switch (order) {
            case "newer" -> findByThreadPaginatedCreatedAtDesc(thread, start, limit);
            case "older" -> findByThreadPaginatedCreatedAtAsc(thread, start, limit);
            case "least_votes" -> findByThreadPaginatedVotesAsc(thread, start, limit);
            default -> findByThreadPaginatedVotesDesc(thread, start, limit);
        };
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserAnswer> findByThreadIdPaginated(final long threadId, final int start, final int limit,
            final String order) {
        return findByThreadPaginated(userThreadService.getVisibleById(threadId), start, limit, order);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserAnswer> listReplies(final long threadId, final long answerId, final int start,
            final int limit, final String order) {
        // Exactly one of threadId / answerId must be set.
        if (!((threadId != 0) ^ (answerId != 0))) {
            throw new IllegalArgumentException("Thread and answer IDs cannot be both set or both missing.");
        }

        final long id = threadId + answerId;

        return answerId != 0
                ? findByAnswerPaginated(getVisibleById(id), start, limit)
                : findByThreadIdPaginated(id, start, limit, order);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserAnswer> findByThreadPaginatedCreatedAtAsc(final UserThread thread, final int start,
            final int limit) {
        LOGGER.debug("Searching for answers of thread {} > order createdAt ASC", thread);
        return userAnswerDao.findByThreadPaginatedCreatedAtAsc(thread, start, limit);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserAnswer> findByThreadPaginatedCreatedAtDesc(final UserThread thread, final int start,
            final int limit) {
        LOGGER.debug("Searching for answers of thread {} > order createdAt DESC", thread);
        return userAnswerDao.findByThreadPaginatedCreatedAtDesc(thread, start, limit);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserAnswer> findByThreadPaginatedVotesAsc(final UserThread thread, final int start,
            final int limit) {
        LOGGER.debug("Searching for answers of thread {} > order votes ASC", thread);
        return userAnswerDao.findByThreadPaginatedVotesAsc(thread, start, limit);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserAnswer> findByThreadPaginatedVotesDesc(final UserThread thread, final int start,
            final int limit) {
        LOGGER.debug("Searching for answers of thread {} > order votes DESC", thread);
        return userAnswerDao.findByThreadPaginatedVotesDesc(thread, start, limit);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserAnswer> findByAnswerPaginated(final UserAnswer answer, final int start,
            final int limit) {
        LOGGER.debug("Searching for answers of answer {}", answer);
        return userAnswerDao.findByAnswerPaginated(answer, start, limit);
    }
}
