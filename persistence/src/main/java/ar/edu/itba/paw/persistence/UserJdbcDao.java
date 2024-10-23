package ar.edu.itba.paw.persistence;

import java.util.List;
import java.util.Objects;

import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.PersistenceContext;

import ar.edu.itba.paw.models.Pagination;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

import ar.edu.itba.paw.models.Image;
import ar.edu.itba.paw.models.Roles;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;

@Repository
public class UserJdbcDao implements UserDao {
    @PersistenceContext
    private EntityManager em;

    @Override
    public User create(final String email, final String password) {
        final User data = new User(email, password);

        try {
            em.persist(data);
        } catch (DataIntegrityViolationException e) {
            throw new InvalidEntryException("Email already in use", e);
        }

        em.flush();
        return data;
    }

    @Override
    public User find(final long id) {
        return em.find(User.class, id);
    }

    @Override
    public User findByEmail(final String email) {
        try {
            return em.createQuery("FROM User WHERE email = :email", User.class)
                    .setParameter("email", email)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<User> searchUsersByText(final String query) {
        String processedQueryStr = query.toLowerCase().trim()
                .replaceAll("[^a-zA-Z0-9.\\s]", "").replaceAll("\\s+", ":* | ") + ":*";

        if (processedQueryStr.isBlank()) {
            return List.of();
        }

        return em.createNativeQuery("""
                SELECT *
                FROM users u
                WHERE to_tsquery('english', :query) @@ to_tsvector('english', email)
                ORDER BY ts_rank_cd(
                    to_tsvector('english', u.email),
                    to_tsquery('english', :query)
                ) DESC, u.email
                """, User.class)
                .setParameter("query", processedQueryStr)
                .setMaxResults(15)
                .getResultList();
    }

    @Override
    public Pagination<User> getAllUsersPaginated(final long pageNum, final long pageSize) {
        List<User> users = em.createQuery("FROM User", User.class)
                .setFirstResult((int) ((pageNum - 1) * pageSize))
                .setMaxResults((int) pageSize)
                .getResultList();

        final long total = (Long) Objects.requireNonNull(em.createQuery("SELECT COUNT(*) FROM User").getSingleResult());

        return new Pagination<>(users, pageNum, pageSize, total);
    }

    @Override
    public Pagination<User> getAllBlockedUsersPaginated(final long pageNum, final long pageSize) {
        List<User> users = em.createQuery("FROM User WHERE 'BLOCKED' IN roles", User.class)
                .setFirstResult((int) ((pageNum - 1) * pageSize))
                .setMaxResults((int) pageSize)
                .getResultList();

        final long total = (Long) Objects
                .requireNonNull(em.createQuery("SELECT COUNT(*) FROM User WHERE 'BLOCKED' IN roles").getSingleResult());

        return new Pagination<>(users, pageNum, pageSize, total);
    }

    @Override
    public void setUserRole(final User user, final Roles role) {
        if (user.addRole(role)) {
            em.merge(user);
            em.flush();
        }
    }

    @Override
    public void removeUserRole(final User user, final Roles role) {
        if (user.removeRole(role)) {
            em.merge(user);
            em.flush();
        }
    }

    @Override
    public void setUserPicture(final User user, final Image image) {
        em.merge(user.setProfilePicture(image));
        em.flush();
    }
}
