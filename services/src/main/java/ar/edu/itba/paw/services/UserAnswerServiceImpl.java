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

@Service
public class UserAnswerServiceImpl implements UserAnswerService {
    private final UserAnswerDao userAnswerDao;

    public UserAnswerServiceImpl(UserAnswerDao userAnswerDao) {this.userAnswerDao = userAnswerDao;}

    @Override
    public UserAnswer create(final UserThread thread, final User user, final String answer){
        try {
            return userAnswerDao.create(user, thread, answer);
        } catch (InvalidEntryException e) {
            throw new UserAlreadyRepliedException("User has already responded this thread!", e);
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
