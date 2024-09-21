package ar.edu.itba.paw.services;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.exceptions.UserAlreadyRepliedException;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;
import ar.edu.itba.paw.persistence.UserAnswerDao;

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

    public UserAnswerServiceImpl(UserAnswerDao userAnswerDao, ImageService imageService, EmailService emailService) {
        this.userAnswerDao = userAnswerDao;

        this.imageService = imageService;
        this.emailService = emailService;
    }

    @Override
    @Transactional
    public UserAnswer create(final UserWithoutRoles user, final UserThread thread,
            final String answer, final List<byte[]> attachments) {
        if (answer.isBlank()) {
            throw new IllegalArgumentException("Answer cannot be empty");
        }

        List<Image> images = attachments.stream().map(imageService::create).toList();

        final UserAnswer ua;
        try {
            ua = userAnswerDao.create(user, thread, answer, images);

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
            throw new UserAlreadyRepliedException("User already replied this thread", e);
        }

        return ua;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UserAnswer> findById(final long id) {
        return userAnswerDao.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserAnswer> findByThreadPaginated(final UserThread thread, final int pageNum,
            final int pageSize) {
        return userAnswerDao.findByThreadIdPaginated(thread.getId(), pageNum, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public void upVote(final UserWithoutRoles user, final UserAnswer answer) {
        try {
            userAnswerDao.upVote(user.getId(), answer.getId());
        } catch (InvalidEntryException e) {
            throw new IllegalArgumentException("User has already voted this answer.", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public void removeVote(final UserWithoutRoles user, final UserAnswer answer) {
        userAnswerDao.removeVote(user.getId(), answer.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasReplied(final UserThread thread, final UserWithoutRoles user) {
        return userAnswerDao.hasReplied(thread.getId(), user.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasVoted(final UserAnswer answer, final UserWithoutRoles user) {
        return userAnswerDao.hasVoted(answer.getId(), user.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public Pagination<UserAnswer> getUpvotedAnswersPaginated(final UserWithoutRoles user, UserThread thread,
            final int pageNum, final int pageSize) {
        return userAnswerDao.getUpvotedAnswersPaginated(user.getId(), thread.getId(), pageNum, pageSize);
    }

    private String getThreadUrl(final long id) {
        return String.format("http://pawserver.it.itba.edu.ar/paw-2024b-08/thread/%d", id);
    }
}
