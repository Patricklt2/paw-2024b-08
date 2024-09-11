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
    public List<UserAnswer> findByThread(final UserThread thread) {
        return userAnswerDao.findByThreadId(thread.getId());
    }

   @Override
    public long count(long threadId){
        return userAnswerDao.count(threadId);
    }

    @Override
    public List<UserAnswer> get(final long threadID, final int page, final int pageSize){
        if (page < 1 || pageSize < 1) {
            throw new IllegalArgumentException("Page and pageSize must be greater than 0");
        }

        return userAnswerDao.get(threadID, page, pageSize);
    }
}
