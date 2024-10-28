package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.EmailValidation;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import javax.persistence.EntityExistsException;
import javax.persistence.NoResultException;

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
        } catch (EntityExistsException e) {
            throw new InvalidEntryException("EmailValidation for user already exists.", e);
        }

        em.refresh(data);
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
        } catch (DataIntegrityViolationException e) {
            throw new InvalidEntryException("EmailValidation is still in use", e);
        }
    }
}
