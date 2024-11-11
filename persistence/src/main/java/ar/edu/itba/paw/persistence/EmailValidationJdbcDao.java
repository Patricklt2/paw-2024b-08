package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.EmailValidation;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

import javax.persistence.*;

import ar.edu.itba.paw.models.User;

@Repository
public class EmailValidationJdbcDao implements EmailValidationDao {
    @PersistenceContext
    private EntityManager em;

    @Override
    public EmailValidation create(final User user, final String token) {
        final EmailValidation data = new EmailValidation(user, token);

        try {
            em.persist(data);
            em.flush();
            em.refresh(data);
        } catch (PersistenceException e) {
            throw new InvalidEntryException("EmailValidation for user already exists.", e);
        }


        return data;
    }

    @Override
    public EmailValidation find(final long id) {
        return em.find(EmailValidation.class, id);
    }

    @Override
    public EmailValidation findByToken(final String token) {
        try {
            return em.createQuery("FROM EmailValidation WHERE token = :token", EmailValidation.class)
                    .setParameter("token", token).getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    @Override
    public void delete(final EmailValidation validation) {
        try {
            em.remove(em.contains(validation) ? validation : em.merge(validation));
            em.flush();
        } catch (PersistenceException e) {
            throw new InvalidEntryException("EmailValidation is still in use", e);
        }
    }
}
