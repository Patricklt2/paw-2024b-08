package ar.edu.itba.paw.persistence;

import java.math.BigInteger;
import java.util.*;

import javax.persistence.*;

import ar.edu.itba.paw.models.*;

import org.springframework.stereotype.Repository;

import ar.edu.itba.paw.models.exceptions.InvalidEntryException;

@Repository
public class UserThreadJpaDao implements UserThreadDao {
    @PersistenceContext
    private EntityManager em;

    @Override
    public UserThread create(User user, String title, String body, List<Tag> tags, List<Image> attachments,
            Community community) {
        final UserThread data = new UserThread(user, title, body, new HashSet<>(attachments), new HashSet<>(tags),
                community);
        final UserThread.Persistable persistable = data.getPersistable();

        try {
            em.persist(persistable);
            em.flush();
        } catch (PersistenceException e) {
            throw new InvalidEntryException("Thread already exists", e);
        }

        return em.find(UserThread.class, persistable.getId());
    }

    /**
     * Retrieves a page of the most recent threads in the DB
     *
     * @param start The first index to retrieve.
     * @param limit The upper limit of threads to retrieve.
     * @param order Order to be sorted by.
     * @return A list of paginated threads in the specified page.
     */
    @SuppressWarnings("unchecked")
    private Pagination<UserThread> getPaginatedSorted(final int start, final int limit, Orders order) {
        final String query = String
                .format("""
                        SELECT id
                        FROM threads_view
                        WHERE is_hidden = FALSE
                        GROUP BY id, created_at, answer_count, popularity
                        %s, created_at DESC
                        LIMIT :limit
                        OFFSET :start
                        """, order.sql());

        final List<Long> threadIds = em.createNativeQuery(query)
                .setParameter("start", start)
                .setParameter("limit", limit)
                .getResultList()
                .stream()
                .map(e -> ((BigInteger) e).longValue())
                .toList();

        final String query2 = String
                .format("""
                        FROM UserThread
                        WHERE id IN :ids
                        %s, createdAt DESC
                        """, order);

        final List<UserThread> threads = em.createQuery(query2, UserThread.class)
                .setParameter("ids", threadIds)
                .getResultList();

        final int total = ((Number) Objects
                .requireNonNull(em.createNativeQuery("""
                        SELECT COUNT(*)
                        FROM (
                            SELECT id
                            FROM threads_view
                            WHERE is_hidden = FALSE
                            GROUP BY id
                        ) AS useless
                        """).getSingleResult())).intValue();

        return new Pagination<>(threads, start, limit, total);
    }

    @Override
    public Pagination<UserThread> getPaginatedCreatedAtAsc(final int start, final int limit) {
        return getPaginatedSorted(start, limit, Orders.CreatedAtAsc);
    }

    @Override
    public Pagination<UserThread> getPaginatedCreatedAtDesc(final int start, final int limit) {
        return getPaginatedSorted(start, limit, Orders.CreatedAtDesc);
    }

    @Override
    public Pagination<UserThread> getPaginatedAnswerCountAsc(final int start, final int limit) {
        return getPaginatedSorted(start, limit, Orders.AnswerCountAsc);
    }

    @Override
    public Pagination<UserThread> getPaginatedAnswerCountDesc(final int start, final int limit) {
        return getPaginatedSorted(start, limit, Orders.AnswerCountDesc);
    }

    @Override
    public Pagination<UserThread> getPaginatedTrending(final int start, final int limit) {
        return getPaginatedSorted(start, limit, Orders.Trending);
    }

    /**
     * Retrieves a page of threads for a community
     *
     * @param start The first index to retrieve.
     * @param limit The upper limit of threads to retrieve.
     * @param order Order to be sorted by.
     * @return A list of paginated threads in the specified page.
     */
    @SuppressWarnings("unchecked")
    private Pagination<UserThread> getByCommunityPaginatedSorted(final int start, final int limit, Orders order,
            Community community) {
        final String query = String
                .format("""
                        SELECT id
                        FROM threads_view
                        WHERE is_hidden = FALSE AND community_id = :communityId
                        GROUP BY id, created_at, answer_count, popularity
                        %s, created_at DESC
                        OFFSET :start
                        LIMIT :limit
                        """, order.sql());

        final List<Long> threadIds = em.createNativeQuery(query)
                .setParameter("communityId", community.getId())
                .setParameter("start", start)
                .setParameter("limit", limit)
                .getResultList()
                .stream()
                .map(e -> ((BigInteger) e).longValue())
                .toList();

        final String query2 = String
                .format("""
                        FROM UserThread
                        WHERE id IN :ids
                        %s, createdAt DESC
                        """, order);

        final List<UserThread> threads = em.createQuery(query2, UserThread.class)
                .setParameter("ids", threadIds)
                .getResultList();

        final int total = ((Number) Objects
                .requireNonNull(em.createNativeQuery("""
                        SELECT COUNT(*)
                        FROM (
                            SELECT id
                            FROM threads_view
                            WHERE is_hidden = FALSE
                                AND community_id = :communityId
                            GROUP BY id
                        ) AS useless
                        """)
                        .setParameter("communityId", community.getId())
                        .getSingleResult()))
                .intValue();

        return new Pagination<>(threads, start, limit, total);
    }

    @Override
    public Pagination<UserThread> getByCommunityPaginatedCreatedAtAsc(final int start, final int limit,
            Community community) {
        return getByCommunityPaginatedSorted(start, limit, Orders.CreatedAtAsc, community);
    }

    @Override
    public Pagination<UserThread> getByCommunityPaginatedCreatedAtDesc(final int start, final int limit,
            Community community) {
        return getByCommunityPaginatedSorted(start, limit, Orders.CreatedAtDesc, community);
    }

    @Override
    public Pagination<UserThread> getByCommunityPaginatedAnswerCountAsc(final int start, final int limit,
            Community community) {
        return getByCommunityPaginatedSorted(start, limit, Orders.AnswerCountAsc, community);
    }

    @Override
    public Pagination<UserThread> getByCommunityPaginatedAnswerCountDesc(final int start, final int limit,
            Community community) {
        return getByCommunityPaginatedSorted(start, limit, Orders.AnswerCountDesc, community);
    }

    @Override
    public Pagination<UserThread> getByCommunityPaginatedTrending(final int start, final int limit,
            Community community) {
        return getByCommunityPaginatedSorted(start, limit, Orders.Trending, community);
    }

    @Override
    public UserThread find(long id) {
        return em.find(UserThread.class, id);
    }

    /**
     * Retrieve the user's threads in the DB
     *
     * @param user  The user to search for.
     * @param start The first index to retrieve.
     * @param limit The upper limit of threads to retrieve.
     * @param order Order to be sorted by.
     * @return A list of paginated threads that the user has created.
     */
    @SuppressWarnings("unchecked")
    private Pagination<UserThread> findByUserPaginatedSorted(final User user, final int start, final int limit,
            Orders order) {
        final String query = String.format("""
                SELECT id
                FROM threads_view
                WHERE user_id = :user
                    AND is_hidden = FALSE
                %s,
                    created_at DESC
                OFFSET :start
                LIMIT :limit
                """, order.sql());

        final List<Long> threadIds = em.createNativeQuery(query)
                .setParameter("user", user.getId())
                .setParameter("start", start)
                .setParameter("limit", limit)
                .getResultList()
                .stream()
                .map(e -> ((BigInteger) e).longValue())
                .toList();

        final String query2 = String.format("""
                FROM UserThread
                WHERE isHidden = FALSE AND id IN :ids
                %s,
                    createdAt DESC
                """, order);

        final List<UserThread> threads = em.createQuery(query2, UserThread.class)
                .setParameter("ids", threadIds)
                .getResultList();

        final int total = ((Number) Objects
                .requireNonNull(em.createNativeQuery("""
                        SELECT COUNT(*)
                        FROM (
                            SELECT id
                            FROM threads_view
                            WHERE is_hidden = FALSE
                                AND user_id = :user
                            GROUP BY id
                        ) AS useless
                        """)
                        .setParameter("user", user.getId())
                        .getSingleResult()))
                .intValue();

        return new Pagination<>(threads, start, limit, total);
    }

    @Override
    public Pagination<UserThread> findByUserPaginatedCreatedAtAsc(final User user, final int start, final int limit) {
        return findByUserPaginatedSorted(user, start, limit, Orders.CreatedAtAsc);
    }

    @Override
    public Pagination<UserThread> findByUserPaginatedCreatedAtDesc(final User user, final int start, final int limit) {
        return findByUserPaginatedSorted(user, start, limit, Orders.CreatedAtDesc);
    }

    @Override
    public Pagination<UserThread> findByUserPaginatedAnswerCountAsc(final User user, final int start, final int limit) {
        return findByUserPaginatedSorted(user, start, limit, Orders.AnswerCountAsc);
    }

    @Override
    public Pagination<UserThread> findByUserPaginatedAnswerCountDesc(final User user, final int start,
            final int limit) {
        return findByUserPaginatedSorted(user, start, limit, Orders.AnswerCountDesc);
    }

    @Override
    public Pagination<UserThread> findByUserPaginatedTrending(final User user, final int start, final int limit) {
        return findByUserPaginatedSorted(user, start, limit, Orders.Trending);
    }

    /**
     * Retrieves the threads that have all the specified tags in the DB
     *
     * @param tags  The tags' ids to search for.
     * @param start The first index to retrieve.
     * @param limit The upper limit of threads to retrieve.
     * @param order Order to be sorted by.
     * @return A list of paginated threads that have the specified tags.
     * @throws IllegalArgumentException If the tags list is empty.
     */
    @SuppressWarnings("unchecked")
    private Pagination<UserThread> findByTagsIdsPaginatedSorted(final List<Long> tags, final int start, final int limit,
            Orders order) {
        if (tags.isEmpty()) {
            return new Pagination<>(List.of(), start, limit, 0);
        }

        final String sql = String
                .format("""
                        SELECT id
                        FROM threads_view
                            LEFT JOIN thread_tags tt ON id = tt.thread_id
                        WHERE is_hidden = FALSE
                            AND tt.tag_id IN ( :tags )
                        GROUP BY id, created_at, answer_count, popularity
                        %s,
                            created_at DESC
                        OFFSET :start
                        LIMIT :limit
                        """, order.sql());

        final List<Long> threadIds = em.createNativeQuery(sql)
                .setParameter("tags", tags)
                .setParameter("start", start)
                .setParameter("limit", limit)
                .getResultList()
                .stream()
                .map(e -> ((BigInteger) e).longValue())
                .toList();

        final String sql2 = String
                .format("""
                        FROM UserThread
                        WHERE id IN :ids
                        %s,
                            createdAt DESC
                        """, order);

        final List<UserThread> threads = em.createQuery(sql2, UserThread.class)
                .setParameter("ids", threadIds)
                .getResultList();

        final int total = ((Number) Objects.requireNonNull(em.createNativeQuery("""
                SELECT COUNT(*)
                FROM (
                    SELECT id
                    FROM threads_view
                        LEFT JOIN thread_tags tt ON id = tt.thread_id
                    WHERE is_hidden = FALSE
                        AND tt.tag_id IN ( :tags )
                    GROUP BY id
                ) AS useless
                """)
                .setParameter("tags", tags)
                .getSingleResult())).intValue();

        return new Pagination<>(threads, start, limit, total);
    }

    @Override
    public Pagination<UserThread> findByTagsIdsPaginatedCreatedAtAsc(final List<Long> tags, final int start,
            final int limit) {
        return findByTagsIdsPaginatedSorted(tags, start, limit, Orders.CreatedAtAsc);
    }

    @Override
    public Pagination<UserThread> findByTagsIdsPaginatedCreatedAtDesc(final List<Long> tags, final int start,
            final int limit) {
        return findByTagsIdsPaginatedSorted(tags, start, limit, Orders.CreatedAtDesc);
    }

    @Override
    public Pagination<UserThread> findByTagsIdsPaginatedAnswerCountAsc(final List<Long> tags, final int start,
            final int limit) {
        return findByTagsIdsPaginatedSorted(tags, start, limit, Orders.AnswerCountAsc);
    }

    @Override
    public Pagination<UserThread> findByTagsIdsPaginatedAnswerCountDesc(final List<Long> tags, final int start,
            final int limit) {
        return findByTagsIdsPaginatedSorted(tags, start, limit, Orders.AnswerCountDesc);
    }

    @Override
    public Pagination<UserThread> findByTagsIdsPaginatedTrending(final List<Long> tags, final int start,
            final int limit) {
        return findByTagsIdsPaginatedSorted(tags, start, limit, Orders.Trending);
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<UserThread> searchByText(final String queryText, final boolean requireAllTerms) {
        String processedQueryStr = queryText.replaceAll("[^a-zA-Z0-9.\\s]", "").toLowerCase().trim();

        if (processedQueryStr.isBlank()) {
            return List.of();
        }

        if (!requireAllTerms) {
            processedQueryStr = processedQueryStr
                    .replaceAll("\\s+", ":* | ") + ":*";
        } else {
            processedQueryStr = processedQueryStr
                    .replaceAll("\\s+", ":* & ") + ":*";
        }

        return em.createNativeQuery("""
                SELECT *
                FROM threads_view
                WHERE to_tsquery('english', :query) @@ to_tsvector('english', title || ' ' || body)
                    AND is_hidden = FALSE
                ORDER BY ts_rank_cd(
                    to_tsvector('english', title || ' ' || body),
                    to_tsquery('english', :query)
                ) DESC
                LIMIT :limit
                """, UserThread.class)
                .setParameter("query", processedQueryStr)
                .setParameter("limit", 10)
                .getResultList();
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<UserThread> searchByTextAndTags(final String queryText, final List<Long> tags,
            final boolean requireAllTerms) {
        String processedQueryStr = queryText.replaceAll("[^a-zA-Z0-9.\\s]", "").toLowerCase().trim();

        if (processedQueryStr.isBlank()) {
            return List.of();
        }

        if (!requireAllTerms) {
            processedQueryStr = processedQueryStr
                    .replaceAll("\\s+", ":* | ") + ":*";
        } else {
            processedQueryStr = processedQueryStr
                    .replaceAll("\\s+", ":* & ") + ":*";
        }

        return em.createNativeQuery("""
                SELECT *
                FROM threads_view
                WHERE to_tsquery('english', :query) @@ to_tsvector('english', title || ' ' || body)
                    AND is_hidden = FALSE
                AND EXISTS (
                    SELECT 1 
                    FROM thread_tags tt 
                    WHERE tt.thread_id = threads_view.id 
                        AND tt.tag_id IN ( :tags )
                )
                ORDER BY ts_rank_cd(
                    to_tsvector('english', title || ' ' || body),
                    to_tsquery('english', :query)
                ) DESC
                LIMIT :limit
                """, UserThread.class)
                .setParameter("query", processedQueryStr)
                .setParameter("tags", tags)
                .setParameter("limit", 10)
                .getResultList();
    }

    @Override
    public void markCorrect(UserThread thread, UserAnswer answer) {
        try {
            em.merge(thread.getPersistable().setCorrect(answer));
            em.flush();
        } catch (PersistenceException e) {
            throw new InvalidEntryException("Thread or answer not found", e);
        }
    }

    @Override
    public void delete(final UserThread thread) {
        hide(thread);
    }

    @Override
    public void close(final UserThread thread) {
        final UserThreadClosed data = new UserThreadClosed(thread);

        try {
            em.persist(data);
            em.flush();
        } catch (PersistenceException e) {
            throw new InvalidEntryException("Thread is already closed", e);
        }
    }

    @Override
    public void open(final UserThread thread) {
        final UserThreadClosed data = em.find(UserThreadClosed.class, thread.getId());

        try {
            em.remove(em.contains(data) ? data : em.merge(data));
            em.refresh(thread);
        } catch (IllegalArgumentException e) {
            throw new InvalidEntryException("Thread is already open", e);
        } catch (PersistenceException e) {
            throw new InvalidEntryException("Thread not found", e);
        }
    }

    @Override
    public void hide(final UserThread thread) {
        final UserThreadHidden data = new UserThreadHidden(thread);

        try {
            em.persist(data);
            em.flush();
        } catch (PersistenceException e) {
            throw new InvalidEntryException("Thread is already hidden", e);
        }
    }

    @Override
    public void unhide(final UserThread thread) {
        final UserThreadHidden data = em.find(UserThreadHidden.class, thread.getId());

        try {
            em.remove(em.contains(data) ? data : em.merge(data));
            em.refresh(thread);
        } catch (IllegalArgumentException e) {
            throw new InvalidEntryException("Thread is already unhidden", e);
        } catch (PersistenceException e) {
            throw new InvalidEntryException("Thread not found", e);
        }
    }

    @Override
    public UserThread getRandomThread() {
        final long total = (long) Objects
                .requireNonNull(em.createQuery("""
                        SELECT COUNT(*)
                        FROM UserThread
                        WHERE isHidden = FALSE
                            AND correct IS NULL
                            AND createdAt >= NOW() - INTERVAL '7 day'
                            AND answerCount <= 3
                        """, Long.class).getSingleResult());

        if (total == 0) {
            return null;
        }

        final int offset = (int) (Math.random() * total);

        try {
            return em.createQuery("""
                    FROM UserThread
                    WHERE isHidden = FALSE
                        AND correct IS NULL
                        AND createdAt >= NOW() - INTERVAL '7 day'
                        AND answerCount <= 3
                    OFFSET :start
                    LIMIT :limit
                    """, UserThread.class)
                    .setParameter("start", Math.max(0, offset))
                    .setParameter("limit", 1)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    @Override
    public UserThread getRandomThreadInCommunity(final Community community) {
        final long total = (long) Objects
                .requireNonNull(em.createQuery("""
                        SELECT COUNT(*)
                        FROM UserThread
                        WHERE isHidden = FALSE
                            AND correct IS NULL
                            AND UserThread.community = :community
                        """, Long.class)
                        .setParameter("community", community)
                        .getSingleResult());

        if (total == 0) {
            return null;
        }

        final int offset = (int) (Math.random() * total);

        try {
            return em.createQuery("""
                    FROM UserThread
                    WHERE isHidden = FALSE
                        AND correct IS NULL
                        AND UserThread.community = :community
                    OFFSET :start
                    LIMIT :limit
                    """, UserThread.class)
                    .setParameter("community", community)
                    .setParameter("start", Math.max(offset, 0))
                    .setParameter("limit", 1)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    private enum Orders {
        CreatedAtAsc("createdAt", "created_at"),
        CreatedAtDesc("createdAt", "created_at", true),
        AnswerCountAsc("answerCount", "answer_count"),
        AnswerCountDesc("answerCount", "answer_count", true),
        Trending("popularity", "popularity", true);

        final String model_query;
        final String table_query;

        Orders(final String model_name, final String table_name) {
            this.model_query = asc(model_name);
            this.table_query = asc(table_name);
        }

        Orders(final String model_name, final String table_name, final boolean desc) {
            if (!desc) {
                throw new UnsupportedOperationException("desc must be true");
            }

            this.model_query = desc(model_name);
            this.table_query = desc(table_name);
        }

        private static String query(final String sort, final String column) {
            return String.format("ORDER BY %s %s", column, sort);
        }

        private static String desc(final String column) {
            return query("DESC", column);
        }

        private static String asc(final String column) {
            return query("ASC", column);
        }

        @Override
        public String toString() {
            return model_query;
        }

        public String sql() {
            return table_query;
        }
    }
}
