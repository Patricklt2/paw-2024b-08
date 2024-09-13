package ar.edu.itba.paw.services;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.exceptions.UserAlreadyRepliedException;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;
import ar.edu.itba.paw.persistence.UserAnswerDao;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserAnswerServiceImpl implements UserAnswerService {
    private final UserAnswerDao userAnswerDao;

    private final ImageService imageService;

    public UserAnswerServiceImpl(UserAnswerDao userAnswerDao, ImageService imageService) {
        this.userAnswerDao = userAnswerDao;

        this.imageService = imageService;
    }

    @Override
    public UserAnswer create(final UserWithoutRoles user, final UserThread thread,
            final String answer,
            final List<byte[]> attachments) {
        if (answer.isBlank()) {
            throw new IllegalArgumentException("Answer cannot be empty");
        }

        List<Image> images = attachments.stream().map(imageService::create).toList();

        try {
            return userAnswerDao.create(user, thread, answer, images);
        } catch (InvalidEntryException e) {
            // TODO: If an Image isn't found in the DB, it throws the same error
            throw new UserAlreadyRepliedException("User already replied this thread", e);
        }
    }

    @Override
    public Optional<UserAnswer> findById(final long id) {
        return userAnswerDao.findById(id);
    }

    @Override
    public Pagination<UserAnswer> findByThreadPaginated(final UserThread thread, final int pageNum,
            final int pageSize) {
        return userAnswerDao.findByThreadIdPaginated(thread.getId(), pageNum, pageSize);
    }

    @Override
    public void upVote(final UserWithoutRoles user, final UserAnswer answer){
        try {
            userAnswerDao.upVote(user.getId(), answer.getId());
        } catch(InvalidEntryException e) {
            throw new IllegalArgumentException("User has already voted this answer.", e);
        }
    }

    @Override
    public void removeVote(final UserWithoutRoles user, final UserAnswer answer){
        userAnswerDao.removeVote(user.getId(),answer.getId());
    }

    @Override
    public boolean hasReplied(final UserThread thread, final UserWithoutRoles user){
        return userAnswerDao.hasReplied(thread.getId(), user.getId());
    }

    @Override
    public boolean hasVoted(final UserAnswer answer, final UserWithoutRoles user){
        return userAnswerDao.hasVoted(answer.getId(), user.getId());
    }

    // Everything below this line is deprecated and will be deleted in the near
    // future

    @Override
    @Deprecated
    public List<UserAnswer> findByThread(final UserThread thread) {
        return userAnswerDao.findByThreadId(thread.getId());
    }

    @Override
    @Deprecated
    public long count(long threadId) {
        return userAnswerDao.count(threadId);
    }

    @Override
    @Deprecated
    public List<UserAnswer> get(final long threadID, final int page, final int pageSize) {
        if (page < 1 || pageSize < 1) {
            throw new IllegalArgumentException("Page and pageSize must be greater than 0");
        }

        return userAnswerDao.get(threadID, page, pageSize);
    }
}
