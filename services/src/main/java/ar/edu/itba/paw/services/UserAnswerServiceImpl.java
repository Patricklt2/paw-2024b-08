package ar.edu.itba.paw.services;

import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.UserAnswer;
import ar.edu.itba.paw.models.UserThread;
import ar.edu.itba.paw.models.exceptions.UserAlreadyRepliedException;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;
import ar.edu.itba.paw.persistence.UserAnswerDao;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

import ar.edu.itba.paw.models.Image;
import ar.edu.itba.paw.models.exceptions.InvalidAttachmentTypeException;

@Service
public class UserAnswerServiceImpl implements UserAnswerService {
    private final UserAnswerDao userAnswerDao;

    private final ImageService imageService;

    public UserAnswerServiceImpl(UserAnswerDao userAnswerDao, ImageService imageService) {
        this.userAnswerDao = userAnswerDao;

        this.imageService = imageService;
    }

    @Override
    public UserAnswer create(final User user, final UserThread thread,
            final String answer,
            final List<byte[]> attachments) {
        if (answer.isBlank()) {
            throw new IllegalArgumentException("Answer cannot be empty");
        }

        try {
            List<Image> images = attachments.stream().map(imageService::create).toList();
            return userAnswerDao.create(user, thread, answer, images);
        } catch (IllegalArgumentException e) {
            throw new InvalidAttachmentTypeException("Unsupported image format", e);
        } catch (InvalidEntryException e) {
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
}
