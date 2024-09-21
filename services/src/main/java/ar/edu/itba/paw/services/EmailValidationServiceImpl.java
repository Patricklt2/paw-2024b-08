package ar.edu.itba.paw.services;

import ar.edu.itba.paw.models.EmailValidation;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;
import ar.edu.itba.paw.persistence.EmailValidationDao;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.Base64.Encoder;
import java.util.Map;
import java.util.Optional;

import ar.edu.itba.paw.models.UserWithoutRoles;

@Service
public class EmailValidationServiceImpl implements EmailValidationService {
    private final EmailValidationDao evDao;
    private final EmailService es;

    public EmailValidationServiceImpl(final EmailValidationDao evDao, final EmailService es) {
        this.evDao = evDao;
        this.es = es;
    }

    @Override
    @Transactional
    public EmailValidation create(final UserWithoutRoles user) {
        try {
            final String token = generateSafeToken();
            final String template = "verificationEmailTemplate";

            EmailValidation validation = evDao.create(user.getId(), token);

            es.sendSimpleMessageTemplate(
                    user.getEmail(),
                    "Verificá tu cuenta de ITBA Exchange",
                    Map.of("url", getUrl(token), "username", user.getUsername()),
                    template);

            return validation;
        } catch (InvalidEntryException e) {
            throw new IllegalArgumentException("Email validation for user already exists.", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<EmailValidation> findById(final long id) {
        return evDao.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<EmailValidation> findByToken(final String token) {
        return evDao.findByToken(token);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<String> getToken(final long id) {
        return evDao.getToken(id);
    }

    @Override
    @Transactional
    public void deleteById(final long id) {
        evDao.deleteById(id);
    }

    @Override
    @Transactional
    public void deleteByToken(final String token) {
        evDao.deleteByToken(token);
    }

    private String generateSafeToken() {
        final SecureRandom random = new SecureRandom();
        final byte[] bytes = new byte[80];
        random.nextBytes(bytes);
        final Encoder encoder = Base64.getUrlEncoder().withoutPadding();
        return encoder.encodeToString(bytes);
    }

    private String getUrl(final String token) {
        // Use in local deployment:
        // return "http://localhost:8080/webapp_war/thread/" + threadId;

        return "http://pawserver.it.itba.edu.ar/paw-2024b-08/verify/" + token;
    }
}
