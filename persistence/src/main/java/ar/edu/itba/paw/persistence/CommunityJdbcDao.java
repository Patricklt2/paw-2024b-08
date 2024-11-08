package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityExistsException;
import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.PersistenceContext;
import java.math.BigInteger;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Repository
public class CommunityJdbcDao implements CommunityDao {
    @PersistenceContext
    private EntityManager em;

    @Override
    public Community create(final User creator, final String community, final Image image, final List<Tag> tags,
            final String description) {
        final Community c = new Community(creator, image, community, new HashSet<>(tags), description);

        try {
            em.persist(c);
        } catch (DataIntegrityViolationException e) {
            throw new InvalidEntryException("User not found", e);
        } catch (EntityExistsException e) {
            throw new InvalidEntryException("Community already exists", e);
        }

        em.flush();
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
    public void setCommunityPicture(final Community community, final Image image) {
        em.merge(community.getPersistable().setCommunityPicture(image));
        em.flush();
    }

    @Override
    @SuppressWarnings("unchecked")
    public Pagination<Community> getAllCommunitiesPaginated(final int pageNum, final int pageSize) {
        final List<Long> communityIds = em
                .createNativeQuery("""
                        SELECT id
                        FROM communities
                        ORDER BY community DESC
                        """)
                .setFirstResult((pageNum - 1) * pageSize)
                .setMaxResults(pageSize)
                .getResultList()
                .stream()
                .map(e -> ((BigInteger) e).longValue())
                .toList();

        final List<Community> communities = em
                .createQuery("""
                        FROM Community
                        WHERE id IN :ids
                        """, Community.class)
                .setParameter("ids", communityIds)
                .getResultList();

        final Number total = (Number) em
                .createQuery("""
                        SELECT COUNT(*)
                        FROM Community
                        """)
                .getSingleResult();

        return new Pagination<>(communities, pageNum, pageSize, total.longValue());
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
        em.merge(community.getPersistable().open());
        em.flush();
    }

    @Override
    public void closeCommunity(final Community community) {
        em.merge(community.getPersistable().close());
        em.flush();
    }

    @Override
    public void deleteCommunity(final Community community) {
        em.remove(community);
        em.flush();
    }
}
