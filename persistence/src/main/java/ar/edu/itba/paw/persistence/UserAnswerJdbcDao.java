package ar.edu.itba.paw.persistence;

import java.math.BigInteger;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.PersistenceContext;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;

import javax.persistence.EntityExistsException;
import javax.persistence.PersistenceException;

@Repository
public class UserAnswerJdbcDao implements UserAnswerDao {
    @PersistenceContext
    private EntityManager em;

    /**
     * Persist an UserAnswer
     * 
     * @param answer The UserAnswer to persist
     * @return The persisted UserAnswer
     */
    private UserAnswer create(final UserAnswer answer) {
        final UserAnswer.Persistable persistable = answer.getPersistable();

        try {
            em.persist(persistable);
        } catch (DataIntegrityViolationException e) {
            throw new InvalidEntryException("User or thread not found", e);
        } catch (EntityExistsException e) {
            throw new InvalidEntryException("Answer already exists", e);
        }

        em.flush();
        return em.find(UserAnswer.class, persistable.getId());
    }

    @Override
    public UserAnswer create(final User user, final UserThread thread, final String body,
            final List<Image> attachments) {
        final UserAnswer data = new UserAnswer(user, thread, body, new HashSet<>(attachments));
        return create(data);
    }

    @Override
    public UserAnswer create(final User user, final UserAnswer parent, final String body,
            final List<Image> attachments) {
        final UserAnswer data = new UserAnswer(user, parent, body, new HashSet<>(attachments));
        final UserAnswer created = create(data);

        parent.addReply(created);
        // em.merge(parent.getPersistable());
        em.flush();
        em.refresh(created);

        return created;
    }

    @Override
    public UserAnswer find(final long id) {
        return em.find(UserAnswer.class, id);
    }

    /**
     * Get the answers to a thread by the thread's id in the DB
     *
     * @param thread   The thread to search answers from.
     * @param pageNum  Page number required.
     * @param pageSize Maximum page size.
     * @return The Paginated thread if found.
     */
    @SuppressWarnings("unchecked")
    private Pagination<UserAnswer> findByThreadPaginatedSorted(final UserThread thread, final int pageNum,
            final int pageSize, Orders order) {
        final String query = String
                .format("""
                        SELECT id
                        FROM answers_view
                        WHERE thread_id = :thread
                            AND level = 0
                            AND is_hidden = FALSE
                        %s,
                            created_at DESC
                        """, order.sql());

        final List<Long> answerIds = em.createNativeQuery(query)
                .setParameter("thread", thread.getId())
                .setFirstResult((pageNum - 1) * pageSize)
                .setMaxResults(pageSize)
                .getResultList()
                .stream()
                .map(e -> ((BigInteger) e).longValue())
                .toList();

        final String query2 = String
                .format("""
                        FROM UserAnswer
                        WHERE id IN :ids
                        %s,
                            createdAt DESC
                        """, order);

        final List<UserAnswer> answers = em.createQuery(query2, UserAnswer.class)
                .setParameter("ids", answerIds)
                .getResultList();

        final long total = ((Number) Objects.requireNonNull(em.createNativeQuery("""
                SELECT COUNT(*)
                FROM (
                    SELECT id
                    FROM answers_view
                    WHERE thread_id = :thread
                        AND is_hidden = FALSE
                        AND level = 0
                    GROUP BY id
                ) AS useless
                """)
                .setParameter("thread", thread.getId())
                .getSingleResult())).longValue();

        return new Pagination<>(answers, pageNum, pageSize, total);
    }

    @Override
    @SuppressWarnings("unchecked")
    public Pagination<UserAnswer> findByAnswerPaginated(final UserAnswer answer, final int pageNum,
            final int pageSize) {

        final List<Long> answerIds = em.createNativeQuery("""
                SELECT id
                FROM answers_view
                WHERE parent_id = :parent
                    AND is_hidden = FALSE
                ORDER BY created_at DESC
                """)
                .setParameter("parent", answer.getId())
                .setFirstResult((pageNum - 1) * pageSize)
                .setMaxResults(pageSize)
                .getResultList()
                .stream()
                .map(e -> ((BigInteger) e).longValue())
                .toList();

        final List<UserAnswer> answers = em.createQuery("""
                FROM UserAnswer
                WHERE id IN :ids
                ORDER BY createdAt DESC
                """, UserAnswer.class)
                .setParameter("ids", answerIds)
                .getResultList();

        final long total = ((Number) Objects.requireNonNull(em.createNativeQuery("""
                SELECT COUNT(*)
                FROM (
                    SELECT id
                    FROM answers_view
                    WHERE parent_id = :parent
                        AND is_hidden = FALSE
                    GROUP BY id
                ) AS useless
                """)
                .setParameter("parent", answer.getId())
                .getSingleResult())).longValue();

        return new Pagination<>(answers, pageNum, pageSize, total);
    }

    @Override
    public Pagination<UserAnswer> findByThreadPaginatedCreatedAtAsc(final UserThread thread, final int pageNum,
            final int pageSize) {
        return findByThreadPaginatedSorted(thread, pageNum, pageSize, Orders.CreatedAtAsc);
    }

    @Override
    public Pagination<UserAnswer> findByThreadPaginatedCreatedAtDesc(final UserThread thread, final int pageNum,
            final int pageSize) {
        return findByThreadPaginatedSorted(thread, pageNum, pageSize, Orders.CreatedAtDesc);
    }

    @Override
    public Pagination<UserAnswer> findByThreadPaginatedVotesAsc(final UserThread thread, final int pageNum,
            final int pageSize) {
        return findByThreadPaginatedSorted(thread, pageNum, pageSize, Orders.VotesAsc);
    }

    @Override
    public Pagination<UserAnswer> findByThreadPaginatedVotesDesc(final UserThread thread, final int pageNum,
            final int pageSize) {
        return findByThreadPaginatedSorted(thread, pageNum, pageSize, Orders.VotesDesc);
    }

    @Override
    public void upvote(final User user, final UserAnswer answer) {
        if (answer.addUpvote(user)) {
            // em.merge(answer.getPersistable());
            em.flush();
        }
    }

    @Override
    public void removeVote(final User user, final UserAnswer answer) {
        if (answer.removeUpvote(user)) {
            em.merge(answer.getPersistable());
            em.flush();
        }
    }

    @Override
    public boolean hasReplied(final User user, final UserThread thread) {
        try {
            return em.createQuery("""
                    SELECT COUNT(a)
                    FROM UserAnswer a
                    WHERE a.thread = :thread
                        AND a.user = :user
                        AND a.level = 0
                    """, Long.class)
                    .setParameter("thread", thread)
                    .setParameter("user", user)
                    .getSingleResult() > 0;
        } catch (NoResultException e) {
            return false;
        }
    }

    @Override
    public boolean hasVoted(final User user, final UserAnswer answer) {
        try {
            return em.createQuery("""
                    SELECT COUNT(answer)
                    FROM UserAnswer answer
                    JOIN answer.upvotes user
                    WHERE answer = :answer
                        AND user = :user
                    """, Long.class)
                    .setParameter("answer", answer)
                    .setParameter("user", user)
                    .getSingleResult() > 0;
        } catch (NoResultException e) {
            return false;
        }
    }

    @Override
    public List<Long> getUpvotedAnswersIds(final User user, final UserThread thread) {
        return em.createQuery("""
                SELECT a.id
                FROM UserAnswer a
                JOIN a.upvotes u
                WHERE u = :user
                    AND a.thread = :thread
                """, Long.class)
                .setParameter("user", user)
                .setParameter("thread", thread)
                .getResultList();
    }

    @Override
    public void hideAnswer(final UserAnswer answer) {
        final UserAnswerHidden data = new UserAnswerHidden(answer);

        try {
            em.persist(data);
            em.flush();
        } catch (DataIntegrityViolationException e) {
            throw new InvalidEntryException("Answer not found", e);
        } catch (PersistenceException e) {
            throw new InvalidEntryException("Answer already hidden", e);
        }
    }

    @Override
    public void unhideAnswer(final UserAnswer answer) {
        final UserAnswerHidden data = em.find(UserAnswerHidden.class, answer.getId());

        try {
            em.remove(data);
        } catch (IllegalArgumentException e) {
            throw new InvalidEntryException("Answer already unhidden", e);
        }

        em.refresh(answer);
    }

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

    private enum Orders {
        CreatedAtAsc("createdAt", "created_at"),
        CreatedAtDesc("createdAt", "created_at", true),
        VotesAsc("votesCount", "votes_count"),
        VotesDesc("votesCount", "votes_count", true);

        final String model_query;
        final String native_query;

        Orders(final String model_name, final String native_name) {
            this.model_query = asc(model_name);
            this.native_query = asc(native_name);
        }

        Orders(final String model_name, final String native_name, final boolean desc) {
            if (!desc) {
                throw new UnsupportedOperationException("desc must be true");
            }

            this.model_query = desc(model_name);
            this.native_query = desc(native_name);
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
            return native_query;
        }
    }
}
