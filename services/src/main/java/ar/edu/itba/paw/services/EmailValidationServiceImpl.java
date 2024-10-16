package ar.edu.itba.paw.services;

import ar.edu.itba.paw.models.EmailValidation;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;
import ar.edu.itba.paw.persistence.EmailValidationDao;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.Base64.Encoder;

import org.springframework.context.i18n.LocaleContextHolder;

import ar.edu.itba.paw.models.User;

@Service
public class EmailValidationServiceImpl implements EmailValidationService {
    private final EmailValidationDao evDao;
    private final EmailService es;

    private final static Logger LOGGER = LoggerFactory.getLogger(EmailValidationServiceImpl.class);

    public EmailValidationServiceImpl(final EmailValidationDao evDao, final EmailService es) {
        this.evDao = evDao;
        this.es = es;
    }

    @Override
    @Transactional
    public EmailValidation create(final User user) {
        try {
            final String token = generateSafeToken();

            EmailValidation validation = evDao.create(user, token);
            LOGGER.debug("Email validation {}", validation);

            es.sendEmailValidation(user, validation, LocaleContextHolder.getLocale());

            LOGGER.info("Created email validation for user {}", user);
            return validation;
        } catch (InvalidEntryException e) {
            LOGGER.error("Email validation for user already exists", e);
            throw new IllegalArgumentException("Email validation for user already exists.", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public EmailValidation findById(final long id) {
        LOGGER.debug("Searching for email validation with id {}", id);
        return evDao.find(id);
    }

    @Override
    @Transactional(readOnly = true)
    public EmailValidation findByToken(final String token) {
        LOGGER.debug("Searching for email validation with token {}", token);
        return evDao.findByToken(token);
    }

    @Override
    @Transactional(readOnly = true)
    public String getToken(final long id) {
        LOGGER.debug("Searching for token of email validation with id {}", id);
        return evDao.find(id).getToken();
    }

    @Override
    @Transactional
    public void delete(final EmailValidation validation) {
        LOGGER.debug("Deleting email validation {}", validation);
        evDao.delete(validation);
        LOGGER.info("Deleted email validation for user id {}", validation.getUserId());
    }

    @Override
    @Transactional
    public void deleteByToken(final String token) {
        evDao.delete(findByToken(token));
        LOGGER.info("Deleted email validation with token {}", token);
    }

    private String generateSafeToken() {
        final SecureRandom random = new SecureRandom();
        final byte[] bytes = new byte[80];
        random.nextBytes(bytes);
        final Encoder encoder = Base64.getUrlEncoder().withoutPadding();
        String token = encoder.encodeToString(bytes);
        LOGGER.debug("Generated token {}", token);
        return token;
    }
}
