package ar.edu.itba.paw.persistence;

import java.math.BigInteger;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.PersistenceContext;
import javax.persistence.PersistenceException;

import ar.edu.itba.paw.models.*;

import org.springframework.stereotype.Repository;

import ar.edu.itba.paw.models.exceptions.InvalidEntryException;

@Repository
public class UserJpaDao implements UserDao {
    @PersistenceContext
    private EntityManager em;

    @Override
    public User create(final String email, final String password, Languages language) {
        final User data = new User(email, password, language);

        try {
            em.persist(data);
            em.flush();
            em.refresh(data);
        } catch (PersistenceException e) {
            throw new InvalidEntryException("Email already in use", e);
        }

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
                .replaceAll("[^a-zA-Z0-9.\\s]", "");

        if (processedQueryStr.isBlank()) {
            return List.of();
        }

        processedQueryStr = processedQueryStr.replaceAll("\\s+", ":* | ") + ":*";

        return em.createNativeQuery("""
                SELECT *
                FROM users u
                WHERE to_tsquery('english', :query) @@ to_tsvector('english', email)
                ORDER BY ts_rank_cd(
                    to_tsvector('english', u.email),
                    to_tsquery('english', :query)
                ) DESC, u.email
                LIMIT :limit
                """, User.class)
                .setParameter("query", processedQueryStr)
                .setParameter("limit", 15)
                .getResultList();
    }

    @Override
    @SuppressWarnings("unchecked")
    public Pagination<User> getAllUsersPaginated(final int start, final int limit) {
        final List<Long> userIds = em
                .createNativeQuery("""
                        SELECT id
                        FROM users
                        ORDER BY id DESC
                        OFFSET :start
                        LIMIT :limit
                        """)
                .setParameter("start", start)
                .setParameter("limit", limit)
                .getResultList()
                .stream()
                .map(e -> ((BigInteger) e).longValue())
                .toList();

        final List<User> users = em
                .createQuery("""
                        FROM User
                        WHERE id IN :ids
                        """, User.class)
                .setParameter("ids", userIds)
                .getResultList();

        final Number total = (Number) em
                .createQuery("""
                        SELECT COUNT(*)
                        FROM User
                        """)
                .getSingleResult();

        return new Pagination<>(users, start, limit, total.intValue());
    }

    @Override
    @SuppressWarnings("unchecked")
    public Pagination<User> getAllUsersByCommunityPaginated(final int start, final int limit,
            final Community community) {
        final List<Long> userIds = em
                .createNativeQuery("""
                        SELECT cu.user_id
                        FROM community_users cu
                            JOIN user_roles ur ON cu.user_id = ur.user_id
                            JOIN roles r ON r.id = ur.role_id
                        WHERE r.role != 'BLOCKED' AND community_id = :communityId
                        ORDER BY user_id DESC
                        OFFSET :start
                        LIMIT :limit
                        """)
                .setParameter("communityId", community.getId())
                .setParameter("start", start)
                .setParameter("limit", limit)
                .getResultList()
                .stream()
                .map(e -> ((BigInteger) e).longValue())
                .toList();

        final List<User> users = em
                .createQuery("""
                        FROM User
                        WHERE id IN :ids
                        """, User.class)
                .setParameter("ids", userIds)
                .getResultList();

        final Number total = (Number) em
                .createQuery("""
                        SELECT COUNT(*)
                        FROM User
                        """)
                .getSingleResult();

        return new Pagination<>(users, start, limit, total.intValue());
    }

    @Override
    @SuppressWarnings("unchecked")
    public Pagination<User> getAllUsersPaginatedScore(final int start, final int limit) {
        final List<Long> userIds = em
                .createNativeQuery("""
                        SELECT user_id
                        FROM user_scores
                        ORDER BY score DESC
                        OFFSET :start
                        LIMIT :limit
                        """)
                .setParameter("start", start)
                .setParameter("limit", limit)
                .getResultList()
                .stream()
                .map(e -> ((BigInteger) e).longValue())
                .toList();

        final List<User> users = em
                .createQuery("""
                        FROM User
                        WHERE id IN :ids
                        ORDER BY score DESC
                        """, User.class)
                .setParameter("ids", userIds)
                .getResultList();

        final Number total = (Number) em
                .createQuery("""
                        SELECT COUNT(*)
                        FROM User
                        """)
                .getSingleResult();

        return new Pagination<>(users, start, limit, total.intValue());
    }

    @Override
    @SuppressWarnings("unchecked")
    public Pagination<User> getAllBlockedUsersPaginated(final int start, final int limit) {
        final List<Long> userIds = em
                .createNativeQuery("""
                        SELECT user_id
                        FROM user_roles
                            JOIN roles ON role_id = roles.id
                        WHERE roles.role = 'BLOCKED'
                        ORDER BY id DESC
                        OFFSET :start
                        LIMIT :limit
                        """)
                .setParameter("start", start)
                .setParameter("limit", limit)
                .getResultList()
                .stream()
                .map(e -> ((BigInteger) e).longValue())
                .toList();

        final List<User> users = em
                .createQuery("""
                        FROM User
                        WHERE id IN :ids
                        ORDER BY id DESC
                        """, User.class)
                .setParameter("ids", userIds)
                .getResultList();

        final Number total = (Number) em
                .createNativeQuery("""
                        SELECT COUNT(*)
                        FROM user_roles
                            JOIN roles ON role_id = roles.id
                        WHERE role = 'BLOCKED'
                        """)
                .getSingleResult();

        return new Pagination<>(users, start, limit, total.intValue());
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
    public void setUserCommunity(final User user, final Community community) {
        if (user.addCommunity(community)) {
            em.merge(user);
            em.flush();
        }
    }

    @Override
    public void removeUserCommunity(final User user, final Community community) {
        if (user.removeCommunity(community)) {
            em.merge(user);
            em.flush();
        }
    }

    @Override
    public void setUserPicture(final User user, final Image image) {
        em.merge(user.setProfilePicture(image));
        em.flush();
    }

    @Override
    public void setPreferredLanguage(final User user, final Languages language) {
        em.merge(user.setLanguage(language));
        em.flush();
    }

    @Override
    public List<Languages> getSupportedLanguages() {
        return em.createQuery("FROM Languages", Languages.class).getResultList();
    }
}
