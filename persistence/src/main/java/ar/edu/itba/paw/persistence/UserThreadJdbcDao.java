package ar.edu.itba.paw.persistence;

import java.math.BigInteger;
import java.util.*;

import javax.persistence.EntityExistsException;
import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.PersistenceContext;

import ar.edu.itba.paw.models.*;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

import ar.edu.itba.paw.models.exceptions.InvalidEntryException;

@Repository
public class UserThreadJdbcDao implements UserThreadDao {
    @PersistenceContext
    private EntityManager em;

    @Override
    public UserThread create(User user, String title, String body, List<Tag> tags, List<Image> attachments, Community community) {
        final UserThread data = new UserThread(user, title, body, new HashSet<>(attachments), new HashSet<>(tags), community);
        final UserThread.Persistable persistable = data.getPersistable();

        try {
            em.persist(persistable);
        } catch (DataIntegrityViolationException e) {
            throw new InvalidEntryException("User or thread not found", e);
        } catch (EntityExistsException e) {
            throw new InvalidEntryException("Thread already exists", e);
        }

        em.flush();
        return em.find(UserThread.class, persistable.getId());
    }

    /**
     * Retrieves a page of the most recent threads in the DB
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @param order    Order to be sorted by.
     * @return A list of paginated threads in the specified page.
     */
    @SuppressWarnings("unchecked")
    private Pagination<UserThread> getPaginatedSorted(final int pageNum, final int pageSize, Orders order) {
        final String query = String
                .format("""
                        SELECT id
                        FROM threads_view
                        WHERE is_hidden = FALSE
                        GROUP BY id, created_at, answer_count
                        %s, created_at DESC
                        """, order.sql());

        final List<Long> threadIds = em.createNativeQuery(query)
                .setFirstResult((pageNum - 1) * pageSize)
                .setMaxResults(pageSize)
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

        final long total = ((Number) Objects
                .requireNonNull(em.createNativeQuery("""
                        SELECT COUNT(*)
                        FROM (
                            SELECT id
                            FROM threads_view
                            WHERE is_hidden = FALSE
                            GROUP BY id
                        ) AS useless
                        """).getSingleResult())).longValue();

        return new Pagination<>(threads, pageNum, pageSize, total);
    }

    @Override
    public Pagination<UserThread> getPaginatedCreatedAtAsc(final int pageNum, final int pageSize) {
        return getPaginatedSorted(pageNum, pageSize, Orders.CreatedAtAsc);
    }

    @Override
    public Pagination<UserThread> getPaginatedCreatedAtDesc(final int pageNum, final int pageSize) {
        return getPaginatedSorted(pageNum, pageSize, Orders.CreatedAtDesc);
    }

    @Override
    public Pagination<UserThread> getPaginatedAnswerCountAsc(final int pageNum, final int pageSize) {
        return getPaginatedSorted(pageNum, pageSize, Orders.AnswerCountAsc);
    }

    @Override
    public Pagination<UserThread> getPaginatedAnswerCountDesc(final int pageNum, final int pageSize) {
        return getPaginatedSorted(pageNum, pageSize, Orders.AnswerCountDesc);
    }

    @Override
    public Pagination<UserThread> getPaginatedHasSolutionAsc(final int pageNum, final int pageSize) {
        return getPaginatedSorted(pageNum, pageSize, Orders.HasSolutionAsc);
    }

    @Override
    public Pagination<UserThread> getPaginatedHasSolutionDesc(final int pageNum, final int pageSize) {
        return getPaginatedSorted(pageNum, pageSize, Orders.HasSolutionDesc);
    }

    /**
     * Retrieves a page of threads for a community
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @param order    Order to be sorted by.
     * @return A list of paginated threads in the specified page.
     */
    @SuppressWarnings("unchecked")
    private Pagination<UserThread> getByCommunityPaginatedSorted(final int pageNum, final int pageSize, Orders order, Community community) {
        final String query = String
                .format("""
                        SELECT id
                        FROM threads_view
                        WHERE is_hidden = FALSE AND community_id = :communityId
                        GROUP BY id, created_at, answer_count
                        %s, created_at DESC
                        """, order.sql());

        final List<Long> threadIds = em.createNativeQuery(query)
                .setParameter("communityId", community.getId())
                .setFirstResult((pageNum - 1) * pageSize)
                .setMaxResults(pageSize)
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

        final long total = ((Number) Objects
                .requireNonNull(em.createNativeQuery("""
                        SELECT COUNT(*)
                        FROM (
                            SELECT id
                            FROM threads_view
                            WHERE is_hidden = FALSE
                            GROUP BY id
                        ) AS useless
                        """).getSingleResult())).longValue();

        return new Pagination<>(threads, pageNum, pageSize, total);
    }

    @Override
    public Pagination<UserThread> getByCommunityPaginatedCreatedAtAsc(final int pageNum, final int pageSize, Community community) {
        return getByCommunityPaginatedSorted(pageNum, pageSize, Orders.CreatedAtAsc, community);
    }

    @Override
    public Pagination<UserThread> getByCommunityPaginatedCreatedAtDesc(final int pageNum, final int pageSize, Community community) {
        return getByCommunityPaginatedSorted(pageNum, pageSize, Orders.CreatedAtDesc, community);
    }

    @Override
    public Pagination<UserThread> getByCommunityPaginatedAnswerCountAsc(final int pageNum, final int pageSize, Community community) {
        return getByCommunityPaginatedSorted(pageNum, pageSize, Orders.AnswerCountAsc, community);
    }

    @Override
    public Pagination<UserThread> getByCommunityPaginatedAnswerCountDesc(final int pageNum, final int pageSize, Community community) {
        return getByCommunityPaginatedSorted(pageNum, pageSize, Orders.AnswerCountDesc, community);
    }

    @Override
    public Pagination<UserThread> getByCommunityPaginatedHasSolutionAsc(final int pageNum, final int pageSize, Community community) {
        return getByCommunityPaginatedSorted(pageNum, pageSize, Orders.HasSolutionAsc, community);
    }

    @Override
    public Pagination<UserThread> getByCommunityPaginatedHasSolutionDesc(final int pageNum, final int pageSize, Community community) {
        return getByCommunityPaginatedSorted(pageNum, pageSize, Orders.HasSolutionDesc, community);
    }

    @Override
    public UserThread find(long id) {
        return em.find(UserThread.class, id);
    }

    /**
     * Retrieve the user's threads in the DB
     *
     * @param user     The user to search for.
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @param order    Order to be sorted by.
     * @return A list of paginated threads that the user has created.
     */
    @SuppressWarnings("unchecked")
    private Pagination<UserThread> findByUserPaginatedSorted(final User user, final int pageNum, final int pageSize,
            Orders order) {
        final String query = String.format("""
                SELECT id
                FROM threads_view
                WHERE user_id = :user
                    AND is_hidden = FALSE
                %s,
                    created_at DESC
                """, order.sql());

        final List<Long> threadIds = em.createNativeQuery(query)
                .setParameter("user", user.getId())
                .setFirstResult((pageNum - 1) * pageSize)
                .setMaxResults(pageSize)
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

        final long total = ((Number) Objects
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
                .longValue();

        return new Pagination<>(threads, pageNum, pageSize, total);
    }

    @Override
    public Pagination<UserThread> findByUserPaginatedCreatedAtAsc(final User user, final int pageNum,
            final int pageSize) {
        return findByUserPaginatedSorted(user, pageNum, pageSize, Orders.CreatedAtAsc);
    }

    @Override
    public Pagination<UserThread> findByUserPaginatedCreatedAtDesc(final User user, final int pageNum,
            final int pageSize) {
        return findByUserPaginatedSorted(user, pageNum, pageSize, Orders.CreatedAtDesc);
    }

    @Override
    public Pagination<UserThread> findByUserPaginatedAnswerCountAsc(final User user, final int pageNum,
            final int pageSize) {
        return findByUserPaginatedSorted(user, pageNum, pageSize, Orders.AnswerCountAsc);
    }

    @Override
    public Pagination<UserThread> findByUserPaginatedAnswerCountDesc(final User user, final int pageNum,
            final int pageSize) {
        return findByUserPaginatedSorted(user, pageNum, pageSize, Orders.AnswerCountDesc);
    }

    @Override
    public Pagination<UserThread> findByUserPaginatedHasSolutionAsc(final User user, final int pageNum,
            final int pageSize) {
        return findByUserPaginatedSorted(user, pageNum, pageSize, Orders.HasSolutionAsc);
    }

    @Override
    public Pagination<UserThread> findByUserPaginatedHasSolutionDesc(final User user, final int pageNum,
            final int pageSize) {
        return findByUserPaginatedSorted(user, pageNum, pageSize, Orders.HasSolutionDesc);
    }

    /**
     * Retrieves the threads that have all the specified tags in the DB
     *
     * @param tags     The tags' ids to search for.
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @param order    Order to be sorted by.
     * @return A list of paginated threads that have the specified tags.
     * @throws IllegalArgumentException If the tags list is empty.
     */
    @SuppressWarnings("unchecked")
    private Pagination<UserThread> findByTagsIdsPaginatedSorted(final List<Long> tags, final int pageNum,
            final int pageSize, Orders order) {
        if (tags.isEmpty()) {
            return new Pagination<>(List.of(), pageNum, pageSize, 0);
        }

        final String sql = String
                .format("""
                        SELECT id
                        FROM threads_view
                            LEFT JOIN thread_tags tt ON id = tt.thread_id
                        WHERE is_hidden = FALSE
                            AND tt.tag_id IN ( :tags )
                        GROUP BY id, created_at, answer_count
                        %s,
                            created_at DESC
                        """, order.sql());

        final List<Long> threadIds = em.createNativeQuery(sql)
                .setParameter("tags", tags)
                .setFirstResult((pageNum - 1) * pageSize)
                .setMaxResults(pageSize)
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

        final long total = ((Number) Objects.requireNonNull(em.createNativeQuery("""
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
                .getSingleResult())).longValue();

        return new Pagination<>(threads, pageNum, pageSize, total);
    }

    @Override
    public Pagination<UserThread> findByTagsIdsPaginatedCreatedAtAsc(final List<Long> tags, final int pageNum,
            final int pageSize) {
        return findByTagsIdsPaginatedSorted(tags, pageNum, pageSize, Orders.CreatedAtAsc);
    }

    @Override
    public Pagination<UserThread> findByTagsIdsPaginatedCreatedAtDesc(final List<Long> tags, final int pageNum,
            final int pageSize) {
        return findByTagsIdsPaginatedSorted(tags, pageNum, pageSize, Orders.CreatedAtDesc);
    }

    @Override
    public Pagination<UserThread> findByTagsIdsPaginatedAnswerCountAsc(final List<Long> tags, final int pageNum,
            final int pageSize) {
        return findByTagsIdsPaginatedSorted(tags, pageNum, pageSize, Orders.AnswerCountAsc);
    }

    @Override
    public Pagination<UserThread> findByTagsIdsPaginatedAnswerCountDesc(final List<Long> tags, final int pageNum,
            final int pageSize) {
        return findByTagsIdsPaginatedSorted(tags, pageNum, pageSize, Orders.AnswerCountDesc);
    }

    @Override
    public Pagination<UserThread> findByTagsIdsPaginatedHasSolutionAsc(final List<Long> tags, final int pageNum,
            final int pageSize) {
        return findByTagsIdsPaginatedSorted(tags, pageNum, pageSize, Orders.HasSolutionAsc);
    }

    @Override
    public Pagination<UserThread> findByTagsIdsPaginatedHasSolutionDesc(final List<Long> tags, final int pageNum,
            final int pageSize) {
        return findByTagsIdsPaginatedSorted(tags, pageNum, pageSize, Orders.HasSolutionDesc);
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<UserThread> searchByText(final String queryText, final boolean requireAllTerms) {
        String processedQueryStr = queryText.replaceAll("[^a-zA-Z0-9.\\s]", "").toLowerCase().trim();

        if(processedQueryStr.isBlank()) {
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
                """, UserThread.class)
                .setParameter("query", processedQueryStr)
                .setMaxResults(10)
                .getResultList();
    }

    @Override
    public UserThreadReport reportUserThread(final User user, final UserThread reportedThread,
            final String reportReason) {
        final UserThreadReport data = new UserThreadReport(user, reportedThread, reportReason);

        try {
            em.persist(data);
        } catch (DataIntegrityViolationException e) {
            throw new InvalidEntryException("User or thread not found", e);
        } catch (EntityExistsException e) {
            throw new InvalidEntryException("Report already exists", e);
        }

        em.flush();
        return data;
    }

    /**
     * Retrieves a page of thread reports in the DB.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of reports per page.
     * @param filter   The filter to be applied when querying.
     * @return A list of paginated thread reports.
     */
    @SuppressWarnings("unchecked")
    private Pagination<UserThreadReport> getThreadReportsPaginated(final int pageNum, final int pageSize,
            ReportFilters filter) {
        final String query = String.format("""
                SELECT r.id
                FROM thread_reports r
                    LEFT JOIN threads_view ON r.thread_id = threads_view.id
                %s
                ORDER BY r.created_at DESC
                """, filter.getSqlQuery());

        final List<Long> reportIds = em.createNativeQuery(query)
                .setFirstResult((pageNum - 1) * pageSize)
                .setMaxResults(pageSize)
                .getResultList()
                .stream()
                .map(e -> ((BigInteger) e).longValue())
                .toList();

        final String query2 = String
                .format("""
                        FROM UserThreadReport
                        %s
                            AND id IN :ids
                        ORDER BY reportDate DESC
                        """, filter.getQuery());

        final List<UserThreadReport> reports = em.createQuery(query2, UserThreadReport.class)
                .setParameter("ids", reportIds)
                .getResultList();

        final String totalQuery = String.format("""
                SELECT COUNT(*)
                FROM (
                    SELECT r.id
                    FROM thread_reports r
                        LEFT JOIN threads_view ON r.thread_id = threads_view.id
                    %s
                    GROUP BY r.id
                ) AS useless
                """, filter.getSqlQuery());

        final long total = ((Number) Objects.requireNonNull(em.createNativeQuery(totalQuery)
                .getSingleResult())).longValue();

        return new Pagination<>(reports, pageNum, pageSize, total);
    }

    @Override
    public Pagination<UserThreadReport> getOpenThreadReportsPaginated(final int pageNum, final int pageSize) {
        return getThreadReportsPaginated(pageNum, pageSize, ReportFilters.Open);
    }

    @Override
    public Pagination<UserThreadReport> getApprovedThreadReportsPaginated(final int pageNum, final int pageSize) {
        return getThreadReportsPaginated(pageNum, pageSize, ReportFilters.Approved);
    }

    @Override
    public Pagination<UserThreadReport> getRejectedThreadReportsPaginated(final int pageNum, final int pageSize) {
        return getThreadReportsPaginated(pageNum, pageSize, ReportFilters.Rejected);
    }

    @Override
    public Pagination<UserThreadReport> getAllThreadReportsPaginated(final int pageNum, final int pageSize) {
        return getThreadReportsPaginated(pageNum, pageSize, ReportFilters.All);
    }

    @Override
    public UserThreadReport findThreadReport(final long id) {
        return em.find(UserThreadReport.class, id);
    }

    @Override
    @SuppressWarnings("unchecked")
    public Pagination<UserThreadReport> getThreadReportsToUserPaginated(final User user, final int pageNum,
            final int pageSize) {
        final List<Long> reportIds = em.createNativeQuery("""
                SELECT r.id
                FROM thread_reports r
                    JOIN threads_view ON r.thread_id = threads_view.id
                WHERE threads_view.user_id = :user
                ORDER BY r.created_at DESC
                """)
                .setParameter("user", user.getId())
                .setFirstResult((pageNum - 1) * pageSize)
                .setMaxResults(pageSize)
                .getResultList()
                .stream()
                .map(e -> ((BigInteger) e).longValue())
                .toList();

        final List<UserThreadReport> reports = em.createQuery("""
                FROM UserThreadReport
                WHERE id IN :ids
                ORDER BY reportDate DESC
                """, UserThreadReport.class)
                .setParameter("ids", reportIds)
                .getResultList();

        final Number total = (Number) Objects.requireNonNull(em.createNativeQuery("""
                SELECT COUNT(*)
                FROM (
                        SELECT r.id
                        FROM thread_reports r
                            JOIN threads_view ON r.thread_id = threads_view.id
                        WHERE threads_view.user_id = :user
                ) AS useless
                """))
                .setParameter("user", user.getId())
                .getSingleResult();

        return new Pagination<>(reports, pageNum, pageSize, total.longValue());
    }

    @Override
    public void markCorrect(UserThread thread, UserAnswer answer) {
        em.merge(thread.getPersistable().setCorrect(answer));
        em.flush();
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
        } catch (DataIntegrityViolationException e) {
            throw new InvalidEntryException("User or thread not found", e);
        } catch (EntityExistsException e) {
            throw new InvalidEntryException("Thread is already closed", e);
        }

        em.flush();
    }

    @Override
    public void open(final UserThread thread) {
        final UserThreadClosed data = em.find(UserThreadClosed.class, thread.getId());

        try {
            em.remove(em.contains(data) ? data : em.merge(data));
        } catch (IllegalArgumentException e) {
            throw new InvalidEntryException("Thread is already open", e);
        }

        em.refresh(thread);
    }

    @Override
    public void hide(final UserThread thread) {
        final UserThreadHidden data = new UserThreadHidden(thread);

        try {
            em.persist(data);
        } catch (DataIntegrityViolationException e) {
            throw new InvalidEntryException("User or thread not found", e);
        } catch (EntityExistsException e) {
            throw new InvalidEntryException("Thread is already hidden", e);
        }

        em.flush();
    }

    @Override
    public void unhide(final UserThread thread) {
        final UserThreadHidden data = em.find(UserThreadHidden.class, thread.getId());

        try {
            em.remove(em.contains(data) ? data : em.merge(data));
        } catch (IllegalArgumentException e) {
            throw new InvalidEntryException("Thread is already unhidden", e);
        }

        em.refresh(thread);
    }

    @Override
    public void setReportStatus(UserThreadReport report, ReportStatus status) {
        em.merge(report.setReportStatus(status));
        em.flush();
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

        final long offset = (long) (Math.random() * total);

        try {
            return em.createQuery("""
                    FROM UserThread
                    WHERE isHidden = FALSE
                        AND correct IS NULL
                        AND createdAt >= NOW() - INTERVAL '7 day'
                        AND answerCount <= 3
                    """, UserThread.class)
                    .setFirstResult((int) offset)
                    .setMaxResults(1)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    };

    private enum Orders {
        CreatedAtAsc("createdAt", "created_at"),
        CreatedAtDesc("createdAt", "created_at", true),
        AnswerCountAsc("answerCount", "answer_count"),
        AnswerCountDesc("answerCount", "answer_count", true),
        HasSolutionAsc("correct", "correct"),
        HasSolutionDesc("correct", "correct", true);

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
