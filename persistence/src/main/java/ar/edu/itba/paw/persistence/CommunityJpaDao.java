package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.PersistenceContext;
import javax.persistence.PersistenceException;

import java.math.BigInteger;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Repository
public class CommunityJpaDao implements CommunityDao {
    @PersistenceContext
    private EntityManager em;

    @Override
    public Community create(final User creator, final String community, final Image image, final List<Tag> tags,
            final String description) {
        final Community.Persistable c = new Community(creator, image, community, new HashSet<>(tags), description)
                .getPersistable();

        try {
            em.persist(c);
            em.flush();
        } catch (PersistenceException e) {
            throw new InvalidEntryException("Community already exists", e);
        }

        return em.find(Community.class, c.getId());
    }

    @Override
    public Community findByName(String community) {
        try {
            return em.createQuery("FROM Community WHERE community = :community", Community.class)
                    .setParameter("community", community)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    @Override
    public boolean userIsInCommunity(final User user, final Community community) {
        return em
                .createNativeQuery("""
                        SELECT COUNT(*)
                        FROM community_users
                        WHERE user_id = :userId
                            AND community_id = :communityId
                        """)
                .setParameter("userId", user.getId())
                .setParameter("communityId", community.getId())
                .getSingleResult()
                .equals(BigInteger.ONE);
    }

    @Override
    public void setCommunityPicture(final Community community, final Image image) {
        try {
            em.merge(community.getPersistable().setCommunityPicture(image));
            em.flush();
            em.refresh(community);
        } catch (PersistenceException e) {
            throw new InvalidEntryException("Community does not exist", e);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public Pagination<Community> getAllCommunitiesPaginated(final int start, final int limit) {
        final List<Long> communityIds = em
                .createNativeQuery("""
                        SELECT id
                        FROM communities_view
                        WHERE is_closed = FALSE
                        ORDER BY follower_count DESC
                        OFFSET :start
                        LIMIT :limit
                        """)
                .setParameter("start", start)
                .setParameter("limit", limit)
                .getResultList()
                .stream()
                .map(e -> ((BigInteger) e).longValue())
                .toList();

        final List<Community> communities = em
                .createQuery("""
                        FROM Community
                        WHERE id IN :ids
                        ORDER BY followerCount DESC
                        """, Community.class)
                .setParameter("ids", communityIds)
                .getResultList();

        final Number total = (Number) em
                .createQuery("""
                        SELECT COUNT(*)
                        FROM Community
                        WHERE isClosed = FALSE
                        """)
                .getSingleResult();

        return new Pagination<>(communities, start, limit, total.intValue());
    }

    @Override
    @SuppressWarnings("unchecked")
    public Map<Community, UserThread> getOneWeeklyThreadPerCommunity() {
        final List<Long> threadIds = em
                .createNativeQuery("""
                        SELECT DISTINCT ON(community_id) id
                        FROM threads
                        WHERE community_id IS NOT NULL
                            AND created_at >= NOW() - INTERVAL '1 week'
                        """)
                .getResultList()
                .stream()
                .map(e -> ((BigInteger) e).longValue())
                .toList();

        final List<UserThread> threads = em
                .createQuery("""
                        FROM UserThread
                        WHERE id IN :ids
                        """, UserThread.class)
                .setParameter("ids", threadIds)
                .getResultList();

        return threads.stream().collect(Collectors.toMap(UserThread::getCommunity, t -> t));
    }

    @Override
    public void openCommunity(final Community community) {
        try {
            em.merge(community.getPersistable().open());
            em.flush();
            em.refresh(community);
        } catch (PersistenceException e) {
            throw new InvalidEntryException("Community doesn't exist", e);
        }
    }

    @Override
    public void closeCommunity(final Community community) {
        try {
            em.merge(community.getPersistable().close());
            em.flush();
            em.refresh(community);
        } catch (PersistenceException e) {
            throw new InvalidEntryException("Community doesn't exist", e);
        }
    }

    @Override
    public void deleteCommunity(final Community community) {
        try {
            em.remove(em.find(Community.Persistable.class, community.getId()));
            em.flush();
        } catch (PersistenceException e) {
            throw new InvalidEntryException("Community does not exist", e);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Community> searchCommunitiesByText(final String query) {
        String processedQueryStr = query.toLowerCase().trim()
                .replaceAll("[^a-zA-Z0-9.\\s]", "");

        if (processedQueryStr.isBlank()) {
            return List.of();
        }

        processedQueryStr = processedQueryStr.replaceAll("\\s+", ":* | ") + ":*";

        return em.createNativeQuery("""
                SELECT *
                FROM communities_view c
                WHERE to_tsquery('english', :query) @@ to_tsvector('english', community)
                ORDER BY ts_rank_cd(
                    to_tsvector('english', c.community),
                    to_tsquery('english', :query)
                ) DESC, c.community
                LIMIT :limit
                """, Community.class)
                .setParameter("query", processedQueryStr)
                .setParameter("limit", 15)
                .getResultList();
    }
}
