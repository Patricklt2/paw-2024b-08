package ar.edu.itba.paw.services;

import ar.edu.itba.paw.models.EmailValidation;
import ar.edu.itba.paw.persistence.EmailValidationDao;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.Base64.Encoder;
import java.util.Optional;


@Service
public class EmailValidationServiceImpl implements EmailValidationService {
    private final EmailValidationDao evDao;
    private final EmailService es;

    public EmailValidationServiceImpl(final EmailValidationDao evDao, final EmailService es){
        this.evDao = evDao;
        this.es = es;
    }

    public EmailValidation create(final long id){

    }

    public Optional<EmailValidation> findById(final long id){

    }

    public Optional<String> getToken(final long id){

    }

    public void deleteById(final long id){

    }

    private String generateSafeToken(final long id) {
        final SecureRandom random = new SecureRandom();
        final byte[] bytes = new byte[40];
        random.nextBytes(bytes);
        final Encoder encoder = Base64.getUrlEncoder().withoutPadding();
        return encoder.encodeToString(bytes);
    }
}
