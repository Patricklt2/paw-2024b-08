package ar.edu.itba.paw.persistence;

import java.math.BigInteger;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.PersistenceException;

import org.springframework.stereotype.Repository;

import ar.edu.itba.paw.models.Community;
import ar.edu.itba.paw.models.Image;
import ar.edu.itba.paw.models.Pagination;
import ar.edu.itba.paw.models.Tag;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.UserArticle;
import ar.edu.itba.paw.models.UserArticleHidden;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;

@Repository
public class UserArticleJpaDao implements UserArticleDao {
    @PersistenceContext
    private EntityManager em;

    @Override
    public UserArticle create(final User user, final String title, final String body, final List<Tag> tags,
            final List<Image> attachments, final Community community) {
        UserArticle.Persistable persistable = new UserArticle(user, title, body, new HashSet<>(attachments),
                new HashSet<>(tags), community).getPersistable();

        try {
            em.persist(persistable);
            em.flush();
        } catch (PersistenceException e) {
            throw new InvalidEntryException("Could not create article", e);
        }

        return find(persistable.getId());
    }

    @Override
    public UserArticle find(final long id) {
        return em.find(UserArticle.class, id);
    }

    @Override
    public void hide(final UserArticle article) {
        final UserArticleHidden data = new UserArticleHidden(article);

        try {
            em.persist(data);
            em.flush();
        } catch (PersistenceException e) {
            throw new InvalidEntryException("Article already hidden", e);
        }
    }

    @Override
    public void unhide(final UserArticle article) {
        final UserArticleHidden data = em.find(UserArticleHidden.class, article.getId());

        if (data == null) {
            throw new InvalidEntryException("Article not hidden", null);
        }

        try {
            em.remove(data);
            em.flush();
        } catch (IllegalArgumentException e) {
            throw new InvalidEntryException("Failed to unhide article", e);
        } catch (PersistenceException e) {
            throw new InvalidEntryException("Article not found", e);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public Pagination<UserArticle> getByCommunityPaginatedCreatedAtAsc(final Community community, final int start,
            final int limit) {
        final List<Long> ids = em.createNativeQuery("""
                        SELECT a.id
                        FROM articles_view a
                        WHERE a.community_id = :community
                            AND is_hidden = FALSE
                        ORDER BY created_at ASC
                        OFFSET :start
                        LIMIT :limit
                """)
                .setParameter("community", community.getId())
                .setParameter("start", start)
                .setParameter("limit", limit)
                .getResultList()
                .stream()
                .map(e -> ((BigInteger) e).longValue())
                .toList();

        final List<UserArticle> articles = em.createQuery("""
                FROM UserArticle
                WHERE id IN :ids
                ORDER BY createdAt ASC
                """, UserArticle.class)
                .setParameter("ids", ids)
                .getResultList();

        final int total = ((Number) Objects.requireNonNull(em.createNativeQuery("""
                SELECT COUNT(*)
                FROM (
                    SELECT id
                    FROM articles_view
                    WHERE community_id = :community
                        AND is_hidden = FALSE
                    GROUP BY id
                ) AS useless
                """)
                .setParameter("community", community.getId())
                .getSingleResult()))
                .intValue();

        return new Pagination<>(articles, start, limit, total);
    }

    @Override
    @SuppressWarnings("unchecked")
    public Pagination<UserArticle> getByCommunityPaginatedCreatedAtDesc(final Community community, final int start,
            final int limit) {
        final List<Long> ids = em.createNativeQuery("""
                        SELECT a.id
                        FROM articles_view a
                        WHERE community_id = :community
                            AND is_hidden = FALSE
                        ORDER BY created_at DESC
                        OFFSET :start
                        LIMIT :limit
                """)
                .setParameter("community", community.getId())
                .setParameter("start", start)
                .setParameter("limit", limit)
                .getResultList()
                .stream()
                .map(e -> ((BigInteger) e).longValue())
                .toList();

        final List<UserArticle> articles = em.createQuery("""
                FROM UserArticle
                WHERE id IN :ids
                ORDER BY createdAt DESC
                """, UserArticle.class)
                .setParameter("ids", ids)
                .getResultList();

        final int total = ((Number) Objects.requireNonNull(em.createNativeQuery("""
                SELECT COUNT(*)
                FROM (
                    SELECT id
                    FROM articles_view
                    WHERE community_id = :community
                        AND is_hidden = FALSE
                    GROUP BY id
                ) AS useless
                """)
                .setParameter("community", community.getId())
                .getSingleResult()))
                .intValue();

        return new Pagination<>(articles, start, limit, total);
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<UserArticle> searchArticlesByText(final String query) {
        String processedQueryStr = query.toLowerCase().trim()
                .replaceAll("[^a-zA-Z0-9.\\s]", "");

        if (processedQueryStr.isBlank()) {
            return List.of();
        }

        processedQueryStr = processedQueryStr.replaceAll("\\s+", ":* | ") + ":*";

        return em.createNativeQuery("""
                SELECT *
                FROM articles_view a
                WHERE to_tsquery('english', :query) @@ to_tsvector('english', title)
                ORDER BY ts_rank_cd(
                    to_tsvector('english', a.title),
                    to_tsquery('english', :query)
                ) DESC, a.title
                LIMIT :limit
                """, UserArticle.class)
                .setParameter("query", processedQueryStr)
                .setParameter("limit", 15)
                .getResultList();
    }
}
