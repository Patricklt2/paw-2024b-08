package ar.edu.itba.paw.services;

import java.util.Optional;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.edu.itba.paw.models.Roles;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.exceptions.UserExistsException;
import ar.edu.itba.paw.persistence.UserDao;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;

@Service
public class UserServiceImpl implements UserService {
    private final UserDao userDao;

    private final EmailValidationService es;

    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(final UserDao userDao, final EmailValidationService es,
            final PasswordEncoder passwordEncoder) {
        this.userDao = userDao;
        this.es = es;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public User create(String email, String password) {
        email = email.toLowerCase();

        if (email.isBlank() || password.isBlank()) {
            throw new IllegalArgumentException("Email and password cannot be empty");
        }

        if (!email.endsWith("@itba.edu.ar")) {
            throw new IllegalArgumentException("Email isn't from ITBA");
        }

        try {
            User user = userDao.create(email, passwordEncoder.encode(password));
            es.create(user);
            return user;
        } catch (InvalidEntryException e) {
            throw new UserExistsException(e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findById(long id) {
        return userDao.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByEmail(String email) {
        return userDao.findByEmail(email.toLowerCase());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<String> getPasswordHash(User user) {
        return userDao.getPasswordHash(user.getId());
    }

    @Override
    @Transactional
    public void setUserRole(long id, Roles role) {
        try {
            userDao.setUserRole(id, role);
        } catch (InvalidEntryException e) {
            throw new IllegalArgumentException("Invalid user role");
        }
    }

    @Override
    public Optional<User> getCurrentUser() {
        Authentication session = SecurityContextHolder.getContext().getAuthentication();

        if (session != null) {
            return userDao.findByEmail(session.getName());
        }

        return Optional.empty();
    }
}
