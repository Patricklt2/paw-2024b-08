package ar.edu.itba.paw.services;

import java.util.Optional;

import org.springframework.stereotype.Service;

import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.exceptions.UserExistsException;
import ar.edu.itba.paw.persistence.UserDao;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;

@Service
public class UserServiceImpl implements UserService {
    private final UserDao userDao;

    public UserServiceImpl(final UserDao userDao) {
        this.userDao = userDao;
    }

    @Override
    public User create(String email, String password) {
        if (email.isBlank() || password.isBlank()) {
            throw new IllegalArgumentException("Email and password cannot be empty");
        }

        if (!email.endsWith("@itba.edu.ar")) {
            throw new IllegalArgumentException("Email isn't from ITBA");
        }

        try {
            return userDao.create(email.toLowerCase(), password);
        } catch (InvalidEntryException e) {
            throw new UserExistsException(e);
        }
    }

    @Override
    public Optional<User> findById(long id) {
        return userDao.findById(id);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return userDao.findByEmail(email.toLowerCase());
    }

    @Override
    public Optional<String> getPasswordHash(User user) {
        return userDao.getPasswordHash(user.getId());
    }
}
