package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityExistsException;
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
        } catch (DataIntegrityViolationException e) {
            throw new InvalidEntryException("User or answer not found", e);
        } catch (EntityExistsException e) {
            throw new InvalidEntryException("Report already exists", e);
        }

        em.flush();
        return data;
    }

    /**
     * Retrieves a page of answer reports in the DB.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of reports per page.
     * @param filter   The filter to be applied when querying.
     * @return A list of paginated answer reports.
     */
    @SuppressWarnings("unchecked")
    private Pagination<UserAnswerReport> getAnswerReportsPaginated(final long pageNum, final long pageSize,
                                                                   ReportFilters filter) {
        final String query = String
                .format("""
                        SELECT r.id
                        FROM answer_reports r
                            JOIN answers_view ON r.answer_id = answers_view.id
                        %s
                        ORDER BY r.created_at DESC
                        """, filter.getSqlQuery());

        final List<Long> reportIds = em.createNativeQuery(query)
                .setFirstResult((int) ((pageNum - 1) * pageSize))
                .setMaxResults((int) pageSize)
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

        final long total = ((Number) Objects.requireNonNull(em.createNativeQuery(totalQuery)
                .getSingleResult())).longValue();

        return new Pagination<>(reports, pageNum, pageSize, total);
    }

    @Override
    public Pagination<UserAnswerReport> getOpenAnswerReportsPaginated(final int pageNum, final int pageSize) {
        return getAnswerReportsPaginated(pageNum, pageSize, ReportFilters.Open);
    }

    @Override
    public Pagination<UserAnswerReport> getApprovedAnswerReportsPaginated(final int pageNum, final int pageSize) {
        return getAnswerReportsPaginated(pageNum, pageSize, ReportFilters.Approved);
    }

    @Override
    public Pagination<UserAnswerReport> getRejectedAnswerReportsPaginated(final int pageNum, final int pageSize) {
        return getAnswerReportsPaginated(pageNum, pageSize, ReportFilters.Rejected);
    }

    @Override
    public Pagination<UserAnswerReport> getAllAnswerReportsPaginated(final int pageNum, final int pageSize) {
        return getAnswerReportsPaginated(pageNum, pageSize, ReportFilters.All);
    }

    @Override
    public UserAnswerReport findAnswerReport(final long id) {
        return em.find(UserAnswerReport.class, id);
    }

    @Override
    @SuppressWarnings("unchecked")
    public Pagination<UserAnswerReport> getAnswerReportsToUserPaginated(final User user, final int pageNum,
                                                                        final int pageSize) {
        final List<Long> reportIds = em.createNativeQuery("""
                SELECT r.id
                FROM answer_reports r
                    JOIN answers_view ON r.answer_id = answers_view.id
                WHERE answers_view.user_id = :user
                ORDER BY r.created_at
                """)
                .setParameter("user", user.getId())
                .setFirstResult((pageNum - 1) * pageSize)
                .setMaxResults(pageSize)
                .getResultList()
                .stream()
                .map(e -> ((BigInteger) e).longValue())
                .toList();

        final List<UserAnswerReport> reports = em.createQuery("""
                FROM UserAnswerReport
                WHERE id = :ids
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

        return new Pagination<>(reports, pageNum, pageSize, total.longValue());
    }

    @Override
    public void setReportStatus(UserAnswerReport userAnswerReport, ReportStatus status) {
        em.merge(userAnswerReport.setReportStatus(status));
        em.flush();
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
    public void setReportStatus(UserThreadReport report, ReportStatus status) {
        em.merge(report.setReportStatus(status));
        em.flush();
    }

    @Override
    public UserArticleReport report(final User user, final UserArticle article, final String reason) {
        final UserArticleReport data = new UserArticleReport(user, article, reason);

        try {
            em.persist(data);
            em.flush();
        } catch (PersistenceException e) {
            throw new InvalidEntryException("Report already exists", e);
        }

        return data;
    }

    @Override
    public void setReportStatus(UserArticleReport report, ReportStatus status) {
        em.merge(report.setReportStatus(status));
        em.flush();
    }

    /**
     * Retrieves a page of article reports in the DB.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of reports per page.
     * @param filter   The filter to be applied when querying.
     * @return A list of paginated thread reports.
     */
    @SuppressWarnings("unchecked")
    private Pagination<UserArticleReport> getArticleReportsPaginated(final int pageNum, final int pageSize,
                                                                   ReportFilters filter) {
        final String query = String.format("""
                SELECT r.id
                FROM article_reports r
                    LEFT JOIN articles_view ON r.article_id = articles_view.id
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

        final long total = ((Number) Objects.requireNonNull(em.createNativeQuery(totalQuery)
                .getSingleResult())).longValue();

        return new Pagination<>(reports, pageNum, pageSize, total);
    }

    @Override
    public Pagination<UserArticleReport> getOpenArticleReportsPaginated(final int pageNum, final int pageSize) {
        return getArticleReportsPaginated(pageNum, pageSize, ReportFilters.Open);
    }

    @Override
    public Pagination<UserArticleReport> getApprovedArticleReportsPaginated(final int pageNum, final int pageSize) {
        return getArticleReportsPaginated(pageNum, pageSize, ReportFilters.Approved);
    }

    @Override
    public Pagination<UserArticleReport> getRejectedArticleReportsPaginated(final int pageNum, final int pageSize) {
        return getArticleReportsPaginated(pageNum, pageSize, ReportFilters.Rejected);
    }

    @Override
    public Pagination<UserArticleReport> getAllArticleReportsPaginated(final int pageNum, final int pageSize) {
        return getArticleReportsPaginated(pageNum, pageSize, ReportFilters.All);
    }

    @Override
    public UserArticleReport findArticleReport(final long id) {
        return em.find(UserArticleReport.class, id);
    }

    @Override
    @SuppressWarnings("unchecked")
    public Pagination<UserArticleReport> getArticleReportsToUserPaginated(final User user, final int pageNum,
                                                                        final int pageSize) {
        final List<Long> reportIds = em.createNativeQuery("""
                SELECT r.id
                FROM article_reports r
                    JOIN articles_view ON r.article_id = articles_view.id
                WHERE articles_view.user_id = :user
                ORDER BY r.created_at
                """)
                .setParameter("user", user.getId())
                .setFirstResult((pageNum - 1) * pageSize)
                .setMaxResults(pageSize)
                .getResultList()
                .stream()
                .map(e -> ((BigInteger) e).longValue())
                .toList();

        final List<UserArticleReport> reports = em.createQuery("""
                FROM UserAnswerReport
                WHERE id = :ids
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

        return new Pagination<>(reports, pageNum, pageSize, total.longValue());
    }
}
