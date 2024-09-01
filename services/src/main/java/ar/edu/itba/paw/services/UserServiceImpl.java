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
        try {
            return userDao.create(email, password);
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
        return userDao.findByEmail(email);
    }

    @Override
    public boolean verify(String email, String password) {
        return userDao.verify(email, password);
    }
}
