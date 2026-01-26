package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.PersistenceException;
import java.math.BigInteger;
import java.util.List;
import java.util.Objects;

@Repository
public class UserReportsJpaDao implements UserReportsDao {
    @PersistenceContext
    private EntityManager em;

    @Override
    public UserAnswerReport reportUserAnswer(final User user, final UserAnswer reportedAnswer,
            final String reportReason) {
        final UserAnswerReport data = new UserAnswerReport(user, reportedAnswer, reportReason);

        try {
            em.persist(data);
            em.flush();
            em.refresh(data);
        } catch (PersistenceException e) {
            throw new InvalidEntryException("Report already exists", e);
        }

        return data;
    }

    @Override
    public void setReportStatus(Report report, ReportStatus status) {
        try {
            em.merge(report.setReportStatus(status));
            em.flush();
        } catch (IllegalArgumentException | PersistenceException e) {
            throw new InvalidEntryException("Report not found", e);
        }
    }

    /**
     * Retrieves a page of answer reports in the DB.
     *
     * @param start  The first index to retrieve.
     * @param limit  the upper limit of reports to retrieve.
     * @param filter The filter to be applied when querying.
     * @return A list of paginated answer reports.
     */
    @SuppressWarnings("unchecked")
    private Pagination<UserAnswerReport> getAnswerReportsPaginated(final int start, final int limit,
            ReportFilters filter) {
        final String query = String
                .format("""
                        SELECT r.id
                        FROM answer_reports r
                            JOIN answers_view ON r.answer_id = answers_view.id
                        %s
                        ORDER BY r.created_at DESC
                        OFFSET :start
                        LIMIT :limit
                        """, filter.getSqlQuery());

        final List<Long> reportIds = em.createNativeQuery(query)
                .setParameter("start", start)
                .setParameter("limit", limit)
                .getResultList()
                .stream()
                .map(e -> ((BigInteger) e).longValue())
                .toList();

        final String query2 = String
                .format("""
                        FROM UserAnswerReport
                        %s
                            AND id IN :ids
                        ORDER BY reportDate DESC
                        """, filter.getQuery());

        final List<UserAnswerReport> reports = em.createQuery(query2, UserAnswerReport.class)
                .setParameter("ids", reportIds)
                .getResultList();

        final String totalQuery = String
                .format("""
                        SELECT COUNT(*)
                            FROM (
                                SELECT r.id
                                FROM answer_reports r
                                    LEFT JOIN answers_view ON r.answer_id = answers_view.id
                                %s
                                GROUP BY r.id
                            ) AS useless
                        """, filter.getSqlQuery());

        final int total = ((Number) Objects.requireNonNull(em.createNativeQuery(totalQuery)
                .getSingleResult())).intValue();

        return new Pagination<>(reports, start, limit, total);
    }

    @Override
    public Pagination<UserAnswerReport> getOpenAnswerReportsPaginated(final int start, final int limit) {
        return getAnswerReportsPaginated(start, limit, ReportFilters.Open);
    }

    @Override
    public Pagination<UserAnswerReport> getApprovedAnswerReportsPaginated(final int start, final int limit) {
        return getAnswerReportsPaginated(start, limit, ReportFilters.Approved);
    }

    @Override
    public Pagination<UserAnswerReport> getRejectedAnswerReportsPaginated(final int start, final int limit) {
        return getAnswerReportsPaginated(start, limit, ReportFilters.Rejected);
    }

    @Override
    public Pagination<UserAnswerReport> getAllAnswerReportsPaginated(final int start, final int limit) {
        return getAnswerReportsPaginated(start, limit, ReportFilters.All);
    }

    @Override
    public UserAnswerReport findAnswerReport(final long id) {
        return em.find(UserAnswerReport.class, id);
    }

    @Override
    @SuppressWarnings("unchecked")
    public Pagination<UserAnswerReport> getAnswerReportsToUserPaginated(final User user, final int start,
            final int limit) {
        final List<Long> reportIds = em.createNativeQuery("""
                SELECT r.id
                FROM answer_reports r
                    JOIN answers_view ON r.answer_id = answers_view.id
                WHERE answers_view.user_id = :user
                ORDER BY r.created_at
                OFFSET :start
                LIMIT :limit
                """)
                .setParameter("user", user.getId())
                .setParameter("start", start)
                .setParameter("limit", limit)
                .getResultList()
                .stream()
                .map(e -> ((BigInteger) e).longValue())
                .toList();

        final List<UserAnswerReport> reports = em.createQuery("""
                FROM UserAnswerReport
                WHERE id IN :ids
                ORDER BY reportDate DESC
                """, UserAnswerReport.class)
                .setParameter("ids", reportIds)
                .getResultList();

        final Number total = (Number) Objects.requireNonNull(em.createNativeQuery("""
                SELECT COUNT(*)
                FROM (
                        SELECT r.id
                        FROM answer_reports r
                            JOIN answers_view ON r.answer_id = answers_view.id
                        WHERE answers_view.user_id = :user
                ) AS useless
                """))
                .setParameter("user", user.getId())
                .getSingleResult();

        return new Pagination<>(reports, start, limit, total.intValue());
    }

    @Override
    public UserThreadReport reportUserThread(final User user, final UserThread reportedThread,
            final String reportReason) {
        final UserThreadReport data = new UserThreadReport(user, reportedThread, reportReason);

        try {
            em.persist(data);
            em.flush();
            em.refresh(data);
        } catch (PersistenceException e) {
            throw new InvalidEntryException("Report already exists", e);
        }

        return data;
    }

    /**
     * Retrieves a page of thread reports in the DB.
     *
     * @param start  The first index to retrieve.
     * @param limit  The upper limit of reports to retrieve.
     * @param filter The filter to be applied when querying.
     * @return A list of paginated thread reports.
     */
    @SuppressWarnings("unchecked")
    private Pagination<UserThreadReport> getThreadReportsPaginated(final int start, final int limit,
            ReportFilters filter) {
        final String query = String.format("""
                SELECT r.id
                FROM thread_reports r
                    LEFT JOIN threads_view ON r.thread_id = threads_view.id
                %s
                ORDER BY r.created_at DESC
                OFFSET :start
                LIMIT :limit
                """, filter.getSqlQuery());

        final List<Long> reportIds = em.createNativeQuery(query)
                .setParameter("start", start)
                .setParameter("limit", limit)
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

        final int total = ((Number) Objects.requireNonNull(em.createNativeQuery(totalQuery)
                .getSingleResult())).intValue();

        return new Pagination<>(reports, start, limit, total);
    }

    @Override
    public Pagination<UserThreadReport> getOpenThreadReportsPaginated(final int start, final int limit) {
        return getThreadReportsPaginated(start, limit, ReportFilters.Open);
    }

    @Override
    public Pagination<UserThreadReport> getApprovedThreadReportsPaginated(final int start, final int limit) {
        return getThreadReportsPaginated(start, limit, ReportFilters.Approved);
    }

    @Override
    public Pagination<UserThreadReport> getRejectedThreadReportsPaginated(final int start, final int limit) {
        return getThreadReportsPaginated(start, limit, ReportFilters.Rejected);
    }

    @Override
    public Pagination<UserThreadReport> getAllThreadReportsPaginated(final int start, final int limit) {
        return getThreadReportsPaginated(start, limit, ReportFilters.All);
    }

    @Override
    public UserThreadReport findThreadReport(final long id) {
        return em.find(UserThreadReport.class, id);
    }

    @Override
    @SuppressWarnings("unchecked")
    public Pagination<UserThreadReport> getThreadReportsToUserPaginated(final User user, final int start,
            final int limit) {
        final List<Long> reportIds = em.createNativeQuery("""
                SELECT r.id
                FROM thread_reports r
                    JOIN threads_view ON r.thread_id = threads_view.id
                WHERE threads_view.user_id = :user
                ORDER BY r.created_at DESC
                OFFSET :start
                LIMIT :limit
                """)
                .setParameter("user", user.getId())
                .setParameter("start", start)
                .setParameter("limit", limit)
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

        return new Pagination<>(reports, start, limit, total.intValue());
    }

    @Override
    public UserArticleReport report(final User user, final UserArticle article, final String reason) {
        final UserArticleReport data = new UserArticleReport(user, article, reason);

        try {
            em.persist(data);
            em.flush();
            em.refresh(data);
        } catch (PersistenceException e) {
            throw new InvalidEntryException("Report already exists", e);
        }

        return data;
    }

    /**
     * Retrieves a page of article reports in the DB.
     *
     * @param start  The first index to retrieve.
     * @param limit  The upper limit of reports to retrieve.
     * @param filter The filter to be applied when querying.
     * @return A list of paginated thread reports.
     */
    @SuppressWarnings("unchecked")
    private Pagination<UserArticleReport> getArticleReportsPaginated(final int start, final int limit,
            ReportFilters filter) {
        final String query = String.format("""
                SELECT r.id
                FROM article_reports r
                    LEFT JOIN articles_view ON r.article_id = articles_view.id
                %s
                ORDER BY r.created_at DESC
                OFFSET :start
                LIMIT :limit
                """, filter.getSqlQuery());

        final List<Long> reportIds = em.createNativeQuery(query)
                .setParameter("start", start)
                .setParameter("limit", limit)
                .getResultList()
                .stream()
                .map(e -> ((BigInteger) e).longValue())
                .toList();

        final String query2 = String
                .format("""
                        FROM UserArticleReport
                        %s
                            AND id IN :ids
                        ORDER BY reportDate DESC
                        """, filter.getQuery());

        final List<UserArticleReport> reports = em.createQuery(query2, UserArticleReport.class)
                .setParameter("ids", reportIds)
                .getResultList();

        final String totalQuery = String.format("""
                SELECT COUNT(*)
                FROM (
                    SELECT r.id
                    FROM article_reports r
                        LEFT JOIN articles_view ON r.article_id = articles_view.id
                    %s
                    GROUP BY r.id
                ) AS useless
                """, filter.getSqlQuery());

        final int total = ((Number) Objects.requireNonNull(em.createNativeQuery(totalQuery)
                .getSingleResult())).intValue();

        return new Pagination<>(reports, start, limit, total);
    }

    @Override
    public Pagination<UserArticleReport> getOpenArticleReportsPaginated(final int start, final int limit) {
        return getArticleReportsPaginated(start, limit, ReportFilters.Open);
    }

    @Override
    public Pagination<UserArticleReport> getApprovedArticleReportsPaginated(final int start, final int limit) {
        return getArticleReportsPaginated(start, limit, ReportFilters.Approved);
    }

    @Override
    public Pagination<UserArticleReport> getRejectedArticleReportsPaginated(final int start, final int limit) {
        return getArticleReportsPaginated(start, limit, ReportFilters.Rejected);
    }

    @Override
    public Pagination<UserArticleReport> getAllArticleReportsPaginated(final int start, final int limit) {
        return getArticleReportsPaginated(start, limit, ReportFilters.All);
    }

    @Override
    public UserArticleReport findArticleReport(final long id) {
        return em.find(UserArticleReport.class, id);
    }

    @Override
    @SuppressWarnings("unchecked")
    public Pagination<UserArticleReport> getArticleReportsToUserPaginated(final User user, final int start,
            final int limit) {
        final List<Long> reportIds = em.createNativeQuery("""
                SELECT r.id
                FROM article_reports r
                    JOIN articles_view ON r.article_id = articles_view.id
                WHERE articles_view.user_id = :user
                ORDER BY r.created_at
                OFFSET :start
                LIMIT :limit
                """)
                .setParameter("user", user.getId())
                .setParameter("start", start)
                .setParameter("limit", limit)
                .getResultList()
                .stream()
                .map(e -> ((BigInteger) e).longValue())
                .toList();

        final List<UserArticleReport> reports = em.createQuery("""
                FROM UserArticleReport
                WHERE id IN :ids
                ORDER BY reportDate DESC
                """, UserArticleReport.class)
                .setParameter("ids", reportIds)
                .getResultList();

        final Number total = (Number) Objects.requireNonNull(em.createNativeQuery("""
                SELECT COUNT(*)
                FROM (
                        SELECT r.id
                        FROM article_reports r
                            JOIN articles_view ON r.article_id = articles_view.id
                        WHERE articles_view.user_id = :user
                ) AS useless
                """))
                .setParameter("user", user.getId())
                .getSingleResult();

        return new Pagination<>(reports, start, limit, total.intValue());
    }
}
