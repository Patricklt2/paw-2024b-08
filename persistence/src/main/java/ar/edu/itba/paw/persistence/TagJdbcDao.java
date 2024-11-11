package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.Tag;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityExistsException;
import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.PersistenceContext;

import java.math.BigInteger;
import java.util.*;

@Repository
public class TagJdbcDao implements TagDao {
    @PersistenceContext
    private EntityManager em;

    @Override
    public Tag create(String tag) {
        final Tag newTag = new Tag(tag);

        try {
            em.persist(newTag);
            em.flush();
        } catch (EntityExistsException e) {
            throw new InvalidEntryException("Tag already exists.", e);
        }

        return newTag;
    }

    @Override
    public Tag find(final long id) {
        return em.find(Tag.class, id);
    }

    @Override
    public Tag findByName(final String name) {
        try {
            return em.createQuery("FROM Tag WHERE tag = :name", Tag.class)
                    .setParameter("name", name).getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    @Override
    public List<Tag> getAll() {
        return em.createQuery("FROM Tag", Tag.class).getResultList();
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Tag> getTrending() {
        final List<Long> ids = em.createNativeQuery("""
                SELECT tag_id
                FROM thread_tags
                GROUP BY tag_id
                ORDER BY COUNT(tag_id) DESC
                """)
                .setMaxResults(10)
                .getResultList()
                .stream()
                .map(e -> ((BigInteger) e).longValue())
                .toList();

        final List<Tag> tags = em.createQuery("""
                FROM Tag
                WHERE id IN (:ids)
                """, Tag.class)
                .setParameter("ids", ids)
                .getResultList();

        return tags;
    }

    @Override
    public void delete(final Tag tag) {
        try {
            em.remove(em.contains(tag) ? tag : em.merge(tag));
            em.flush();
        } catch (DataIntegrityViolationException e) {
            throw new InvalidEntryException("Tag is still in use", e);
        }
    }

    @Override
    public List<Tag> getTags(List<String> tags) {
        if (tags == null || tags.isEmpty()) {
            return List.of();
        }

        return em.createQuery("FROM Tag WHERE tag IN (:tags)", Tag.class)
                .setParameter("tags", tags)
                .getResultList();
    }
}
