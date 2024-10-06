package ar.edu.itba.paw.persistence;

import java.sql.Array;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;

import java.sql.Timestamp;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@Repository
public class UserAnswerJdbcDao implements UserAnswerDao {
    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert jdbcInsert;

    private final SimpleJdbcInsert reportsJdbcInsert;
    private final SimpleJdbcInsert votesJdbcInsert;
    private final SimpleJdbcInsert attachmentsJdbcInsert;
    private final SimpleJdbcInsert hiddenJdbcInsert;
    private final SimpleJdbcInsert answerReplyJdbcInsert;

    private static final RowMapper<UserAnswer> ROW_MAPPER = (rs, rowNum) -> {
        final Array attachmentsArray = rs.getArray("attachments");
        final List<Long> attachments = Objects.isNull(attachmentsArray)
                ? List.of()
                // Please, don't ask
                : Arrays.stream((Object[]) attachmentsArray.getArray()).map(o -> (Long) o).toList();

        return new UserAnswer(
                rs.getLong("id"),
                new UserWithoutRoles(rs.getLong("user_id"),
                        rs.getString("email"),
                        rs.getLong("image_id")),
                rs.getLong("thread_id"),
                rs.getString("body"),
                rs.getTimestamp("created_at"),
                attachments,
                rs.getLong("vote_count"),
                rs.getBoolean("is_hidden"),
                rs.getLong("level"),
                rs.getLong("reply_count") > 0);
    };

    private static final RowMapper<UserAnswerReport> REPORT_ROW_MAPPER = (rs, rownum) -> {
        final Array attachmentsArray = rs.getArray("attachments");
        final List<Long> attachments = Objects.isNull(attachmentsArray)
                ? List.of()
                // Please, don't ask
                : Arrays.stream((Object[]) attachmentsArray.getArray()).map(o -> (Long) o).toList();

        return new UserAnswerReport(rs.getLong("ar_id"),
                new UserWithoutRoles(rs.getLong("u_id"),
                        rs.getString("u_email"),
                        rs.getLong("u_image_id")),
                new UserAnswer(rs.getLong("a_id"),
                        new UserWithoutRoles(rs.getLong("ru_id"),
                                rs.getString("ru_email"),
                                rs.getLong("ru_image_id")),
                        rs.getLong("a_thread_id"),
                        rs.getString("a_body"),
                        rs.getTimestamp("a_created_at"),
                        attachments,
                        rs.getLong("vote_count"),
                        rs.getBoolean("is_hidden"),
                        rs.getLong("level"),
                        rs.getLong("reply_count") > 0),
                rs.getString("ar_report_reason"),
                rs.getTimestamp("ar_created_at"),
                ReportStatus.valueOf(rs.getString("rs_status")));
    };

    public UserAnswerJdbcDao(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        jdbcInsert = new SimpleJdbcInsert(ds).withTableName("answers").usingGeneratedKeyColumns("id", "created_at");

        reportsJdbcInsert = new SimpleJdbcInsert(ds).withTableName("answer_reports").usingGeneratedKeyColumns("id");
        votesJdbcInsert = new SimpleJdbcInsert(ds).withTableName("answer_upvotes");
        attachmentsJdbcInsert = new SimpleJdbcInsert(ds).withTableName("answer_attachments");
        hiddenJdbcInsert = new SimpleJdbcInsert(ds).withTableName("answer_hidden");
        answerReplyJdbcInsert = new SimpleJdbcInsert(ds).withTableName("answer_replies");
    }

    @Override
    public UserAnswer create(final UserWithoutRoles user, final UserThread thread, final String answer,
            final List<Image> attachments) {
        Map<String, Object> data = Map.of("user_id", user.getId(), "thread_id", thread.getId(), "body", answer);

        long id;
        try {
            id = ((Number) Objects.requireNonNull(jdbcInsert.executeAndReturnKeyHolder(data).getKeys()).get("id"))
                    .longValue();
        } catch (DataIntegrityViolationException e) {
            throw new InvalidEntryException("Answer with that UserId already exists", e);
        } catch (NullPointerException e) {
            throw new IllegalStateException("Unexpected error creating answer (KeyHolder is null)", e);
        }

        Timestamp createdAt = new Timestamp(System.currentTimeMillis());

        try {
            attachments.forEach(attch -> {
                Map<String, Long> imageData = Map.of("answer_id", id, "image_id", attch.getId());
                attachmentsJdbcInsert.execute(imageData);
            });
        } catch (DataIntegrityViolationException e) {
            throw new InvalidEntryException("Attachment not found in DB", e);
        }

        return new UserAnswer(id, user, thread.getId(), answer, createdAt,
                attachments.stream().map(Image::getId).toList());
    }

    @Override
    public UserAnswer create(final UserWithoutRoles user, final UserAnswer answer, final String body,
            final List<Image> attachments) {
        Map<String, Object> data = Map.of("user_id", user.getId(), "thread_id", answer.getThreadId(), "body",
                body);
        long id;
        try {
            id = ((Number) Objects.requireNonNull(jdbcInsert.executeAndReturnKeyHolder(data).getKeys()).get("id"))
                    .longValue();

        } catch (DataIntegrityViolationException e) {
            throw new InvalidEntryException("Answer with that UserId already exists", e);
        } catch (NullPointerException e) {
            throw new IllegalStateException("Unexpected error creating answer (KeyHolder is null)", e);
        }

        try {
            Map<String, Object> data2 = Map.of("parent_id", answer.getId(), "reply_id", id, "level", answer.getLevel());
            answerReplyJdbcInsert.execute(data2);
        } catch (DataIntegrityViolationException e) {
            throw new InvalidEntryException("Answer to be replied / Reply does not exist", e);
        }

        Timestamp createdAt = new Timestamp(System.currentTimeMillis());

        try {
            attachments.forEach(attch -> {
                Map<String, Long> imageData = Map.of("answer_id", id, "image_id", attch.getId());
                attachmentsJdbcInsert.execute(imageData);
            });
        } catch (DataIntegrityViolationException e) {
            throw new InvalidEntryException("Attachment not found in DB", e);
        }

        return new UserAnswer(id, user, answer.getThreadId(), body, createdAt,
                attachments.stream().map(Image::getId).toList());
    }

    @Override
    public Optional<UserAnswer> findById(final long id) {
        return jdbcTemplate
                .query("""
                        SELECT a.*,
                            u.email,
                            u.image_id,
                            (ah.answer_id IS NOT NULL) AS is_hidden,
                            COALESCE(COUNT(au.user_id), 0) AS vote_count,
                            ARRAY_AGG(DISTINCT aa.image_id) FILTER (WHERE aa.image_id IS NOT NULL) AS attachments,
                            COALESCE(ar.level, 0) as level,
                            COALESCE(COUNT(my_childs.reply_id), 0) AS reply_count
                        FROM answers a
                            JOIN users u ON a.user_id = u.id
                            LEFT JOIN answer_upvotes au ON au.answer_id = a.id
                            LEFT JOIN answer_attachments aa ON aa.answer_id = a.id
                            LEFT JOIN answer_hidden ah ON ah.answer_id = a.id
                            LEFT JOIN answer_replies ar ON ar.reply_id = a.id
                            LEFT JOIN answer_replies my_childs ON my_childs.parent_id = a.id
                        WHERE a.id = ?
                        GROUP BY a.id,
                            u.email,
                            ah.answer_id,
                            u.image_id,
                            ar.level;
                        """,
                        ROW_MAPPER, id)
                .stream().findFirst();
    }

    @Override
    @Deprecated(forRemoval = true)
    public Pagination<UserAnswer> findByThreadIdPaginated(final long threadId, final int pageNum, final int pageSize) {
        List<UserAnswer> answers = jdbcTemplate
                .query("""
                        SELECT a.*,
                            u.email,
                            u.image_id,
                            (ah.answer_id IS NOT NULL) AS is_hidden,
                            COALESCE(COUNT(au.user_id), 0) AS vote_count,
                            ARRAY_AGG(DISTINCT aa.image_id) FILTER (WHERE aa.image_id IS NOT NULL) AS attachments,
                            COALESCE(ar.level, 0) as level,
                            COALESCE(COUNT(my_childs.reply_id), 0) AS reply_count
                        FROM answers a
                              JOIN users u ON a.user_id = u.id
                              LEFT JOIN answer_upvotes au ON au.answer_id = a.id
                              LEFT JOIN answer_attachments aa ON a.id = aa.answer_id
                              LEFT JOIN answer_hidden ah ON ah.answer_id = a.id
                              LEFT JOIN answer_replies ar ON ar.reply_id = a.id
                              LEFT JOIN answer_replies my_childs ON my_childs.parent_id = a.id
                        WHERE a.thread_id = ? AND ar.parent_id IS NULL AND ah.answer_id IS NULL
                        GROUP BY a.id,
                              a.created_at,
                              u.email,
                              ah.answer_id,
                              u.image_id,
                              ar.level
                        ORDER BY vote_count DESC,
                              a.created_at DESC
                        LIMIT ? OFFSET ?;
                        """,
                        ROW_MAPPER, threadId, pageSize, (pageNum - 1) * pageSize);

        long total = Objects
                .requireNonNull(jdbcTemplate.queryForObject(
                        "SELECT count(*) FROM answers a LEFT JOIN answer_replies ar ON ar.reply_id = a.id LEFT JOIN answer_hidden ah ON a.id = ah.answer_id WHERE a.thread_id = ? AND ar.parent_id IS NULL AND ah.answer_id IS NULL",
                        Long.class, threadId));

        return new Pagination<>(answers, pageNum, pageSize, total);
    }

    /**
     * Get the answers to a thread by the thread's id in the DB
     *
     * @param threadId The thread to search answers from.
     * @param pageNum  Page number required.
     * @param pageSize Maximum page size.
     * @return The Paginated thread if found.
     */
    private Pagination<UserAnswer> findByThreadIdPaginatedSorted(final long threadId, final int pageNum,
            final int pageSize, Orders order) {
        final String query = String
                .format("""
                        SELECT a.*,
                            u.email,
                            u.image_id,
                            (ah.answer_id IS NOT NULL) AS is_hidden,
                            COALESCE(COUNT(au.user_id), 0) AS vote_count,
                            ARRAY_AGG(DISTINCT aa.image_id) FILTER (
                                WHERE aa.image_id IS NOT NULL
                            ) AS attachments,
                            COALESCE(ar.level, 0) as level,
                            COALESCE(COUNT(my_childs.reply_id), 0) AS reply_count
                        FROM answers a
                            JOIN users u ON a.user_id = u.id
                            LEFT JOIN answer_upvotes au ON au.answer_id = a.id
                            LEFT JOIN answer_attachments aa ON a.id = aa.answer_id
                            LEFT JOIN answer_hidden ah ON ah.answer_id = a.id
                            LEFT JOIN answer_replies ar ON ar.reply_id = a.id
                            LEFT JOIN answer_replies my_childs ON my_childs.parent_id = a.id
                        WHERE a.thread_id = ?
                            AND ar.parent_id IS NULL
                        GROUP BY a.id,
                            a.created_at,
                            u.email,
                            ah.answer_id,
                            u.image_id,
                            ar.level
                        %s,
                            a.created_at DESC
                        LIMIT ? OFFSET ?;
                        """, order);

        List<UserAnswer> answers = jdbcTemplate
                .query(query,
                        ROW_MAPPER, threadId, pageSize, (pageNum - 1) * pageSize);

        long total = Objects
                .requireNonNull(jdbcTemplate.queryForObject("""
                        SELECT count(*)
                        FROM answers a
                        LEFT JOIN answer_replies ar ON ar.reply_id = a.id
                        LEFT JOIN answer_hidden ah ON ah.answer_id = a.id
                        WHERE a.thread_id = ? AND ar.parent_id IS NULL AND ah.answer_id IS NULL""",
                        Long.class, threadId));

        return new Pagination<>(answers, pageNum, pageSize, total);
    }

    @Override
    public Pagination<UserAnswer> findByAnswerIdPaginated(final long answerId, final int pageNum, final int pageSize) {
        List<UserAnswer> answers = jdbcTemplate
                .query("""
                        SELECT a.*,
                            u.email,
                            u.image_id,
                            (ah.answer_id IS NOT NULL) AS is_hidden,
                            COALESCE(COUNT(au.user_id), 0) AS vote_count,
                            ARRAY_AGG(DISTINCT aa.image_id) FILTER (WHERE aa.image_id IS NOT NULL) AS attachments,
                            COALESCE(ar.level, 0) as level,
                            COALESCE(COUNT(my_childs.reply_id), 0) AS reply_count
                        FROM answers a
                            JOIN users u ON a.user_id = u.id
                            LEFT JOIN answer_upvotes au ON au.answer_id = a.id
                            LEFT JOIN answer_attachments aa ON aa.answer_id = a.id
                            LEFT JOIN answer_hidden ah ON ah.answer_id = a.id
                            LEFT JOIN answer_replies ar ON ar.reply_id = a.id
                            LEFT JOIN answer_replies my_childs ON my_childs.parent_id = a.id
                        WHERE ar.parent_id = ? AND ah.answer_id IS NULL
                        GROUP BY a.id,
                            a.created_at,
                            u.email,
                            ah.answer_id,
                            u.image_id,
                            ar.level
                        ORDER BY a.created_at DESC
                        LIMIT ? OFFSET ?;
                        """, ROW_MAPPER, answerId, pageSize, (pageNum - 1) * pageSize);

        long total = Objects
                .requireNonNull(jdbcTemplate.queryForObject("""
                        SELECT count(*)
                        FROM answers a
                        LEFT JOIN answer_replies ar ON ar.reply_id = a.id
                        LEFT JOIN answer_hidden ah ON ah.answer_id = a.id
                        WHERE ar.parent_id = ? AND ah.answer_id IS NULL""",
                        Long.class, answerId));

        return new Pagination<>(answers, pageNum, pageSize, total);
    }

    @Override
    public Pagination<UserAnswer> findByThreadIdPaginatedCreatedAtAsc(final long threadId, final int pageNum,
            final int pageSize) {
        return findByThreadIdPaginatedSorted(threadId, pageNum, pageSize, Orders.CreatedAtAsc);
    }

    @Override
    public Pagination<UserAnswer> findByThreadIdPaginatedCreatedAtDesc(final long threadId, final int pageNum,
            final int pageSize) {
        return findByThreadIdPaginatedSorted(threadId, pageNum, pageSize, Orders.CreatedAtDesc);
    }

    @Override
    public Pagination<UserAnswer> findByThreadIdPaginatedVotesAsc(final long threadId, final int pageNum,
            final int pageSize) {
        return findByThreadIdPaginatedSorted(threadId, pageNum, pageSize, Orders.VotesAsc);
    }

    @Override
    public Pagination<UserAnswer> findByThreadIdPaginatedVotesDesc(final long threadId, final int pageNum,
            final int pageSize) {
        return findByThreadIdPaginatedSorted(threadId, pageNum, pageSize, Orders.VotesDesc);
    }

    @Override
    public void upVote(final long userId, final long answerId) {
        try {
            votesJdbcInsert.execute(Map.of("user_id", userId, "answer_id", answerId));
        } catch (DataIntegrityViolationException e) {
            throw new InvalidEntryException("User has already voted this answer!", e);
        }
    }

    @Override
    public void removeVote(final long userId, final long answerId) {
        jdbcTemplate.update("DELETE FROM answer_upvotes WHERE (answer_id = ? AND user_id = ?)", answerId, userId);
    }

    @Override
    public boolean hasReplied(final long threadId, final long userId) {
        return jdbcTemplate.query(
                "SELECT EXISTS(SELECT 1 FROM answers a LEFT JOIN answer_replies ar ON ar.reply_id = a.id WHERE a.thread_id = ? AND a.user_id = ? AND ar.parent_id IS NULL) AS value",
                (rs, rn) -> rs.getBoolean("value"), threadId, userId).getFirst();
    }

    @Override
    public boolean hasVoted(final long answerId, final long userId) {
        return jdbcTemplate
                .query("SELECT EXISTS(SELECT 1 FROM answer_upvotes WHERE answer_id = ? AND user_id = ?) AS value",
                        (rs, rn) -> rs.getBoolean("value"), answerId, userId)
                .getFirst();
    }

    @Override
    public Pagination<UserAnswer> getUpvotedAnswersPaginated(final long userId, final long threadId, final int pageNum,
            final int pageSize) {
        List<UserAnswer> answers = jdbcTemplate
                .query("""
                        SELECT a.*,
                            u.email,
                            u.image_id,
                            (ah.answer_id IS NOT NULL) AS is_hidden,
                            COALESCE(COUNT(au.user_id), 0) AS vote_count,
                            ARRAY_AGG(DISTINCT aa.image_id) FILTER (WHERE aa.image_id IS NOT NULL) AS attachments,
                            COALESCE(ar.level, 0) as level,
                            COALESCE(COUNT(my_childs.reply_id), 0) AS reply_count
                        FROM answer_upvotes au
                            JOIN answers a ON au.answer_id = a.id
                            JOIN users u ON a.user_id = u.id
                            LEFT JOIN answer_attachments aa ON a.id = aa.answer_id
                            LEFT JOIN answer_hidden ah ON a.id = ah.answer_id
                            LEFT JOIN answer_replies ar ON ar.reply_id = a.id
                            LEFT JOIN answer_replies my_childs ON my_childs.parent_id = a.id
                        WHERE au.user_id = ?
                            AND a.thread_id = ?
                        GROUP BY a.id,
                            a.created_at,
                            u.email,
                            u.image_id,
                            ah.answer_id,
                            ar.level
                        ORDER BY a.created_at DESC
                        LIMIT ? OFFSET ?;
                        """,
                        ROW_MAPPER, userId, threadId, pageSize, (pageNum - 1) * pageSize);

        long total = Objects
                .requireNonNull(jdbcTemplate.queryForObject("SELECT count(*) FROM answers WHERE thread_id = ?",
                        Long.class, threadId));

        return new Pagination<>(answers, pageNum, pageSize, total);
    }

    @Override
    public List<Long> getUpvotedAnswersIds(final long userId, final long threadId) {
        return jdbcTemplate.queryForList("""
                SELECT a.id
                FROM answers a
                    JOIN answer_upvotes au ON a.id = au.answer_id
                WHERE au.user_id = ?
                    AND a.thread_id = ?;
                """, Long.class, userId, threadId);
    }

    @Override
    public UserAnswerReport reportUserAnswer(final UserWithoutRoles user, final UserAnswer reportedAnswer,
            final String reportReason) {

        final long status_id = Objects.requireNonNull(jdbcTemplate.queryForObject(
                "SELECT id FROM report_status WHERE status LIKE ?", long.class, ReportStatus.OPEN.toString()));

        Map<String, Object> data = Map.of("user_id", user.getId(), "answer_id", reportedAnswer.getId(), "reported_id",
                reportedAnswer.getUser().getId(), "report_reason", reportReason, "report_status", status_id);

        long id;
        try {
            id = ((Number) Objects.requireNonNull(reportsJdbcInsert.executeAndReturnKeyHolder(data).getKeys())
                    .get("id"))
                    .longValue();
        } catch (DataIntegrityViolationException e) {
            throw new InvalidEntryException("Answer, User, or reported User doesn't exist", e);
        }

        Timestamp createdAt = new Timestamp(System.currentTimeMillis());

        return new UserAnswerReport(id, user, reportedAnswer, reportReason, createdAt, ReportStatus.OPEN);
    }

    @Override
    @Deprecated(forRemoval = true)
    public Pagination<UserAnswerReport> getAnswerReports(final long pageNum, final long pageSize) {
        List<UserAnswerReport> reports = jdbcTemplate
                .query("""
                        SELECT ar.id AS ar_id,
                            ar.report_reason AS ar_report_reason,
                            ar.created_at AS ar_created_at,
                            rs.status AS rs_status,
                            u.id AS u_id,
                            u.email AS u_email,
                            u.image_id AS u_image_id,
                            a.id AS a_id,
                            a.thread_id AS a_thread_id,
                            a.body AS a_body,
                            a.created_at AS a_created_at,
                            ru.id AS ru_id,
                            ru.email AS ru_email,
                            ru.image_id AS ru_image_id,
                            (ah.answer_id IS NOT NULL) AS is_hidden,
                            COALESCE(COUNT(au.user_id), 0) AS vote_count,
                            ARRAY_AGG(DISTINCT aa.image_id) FILTER (
                                WHERE aa.image_id IS NOT NULL
                            ) AS attachments,
                            COALESCE(ra.level, 0) as level,
                            COALESCE(COUNT(my_childs.reply_id), 0) AS reply_count
                        FROM answer_reports ar
                            JOIN report_status rs ON ar.report_status = rs.id
                            JOIN users u ON ar.user_id = u.id
                            JOIN answers a ON ar.answer_id = a.id
                            JOIN users ru ON a.user_id = ru.id
                            LEFT JOIN answer_attachments aa ON a.id = aa.answer_id
                            LEFT JOIN answer_upvotes au ON a.id = au.answer_id
                            LEFT JOIN answer_hidden ah ON a.id = ah.answer_id
                            LEFT JOIN answer_replies ra ON ra.reply_id = a.id
                            LEFT JOIN answer_replies my_childs ON my_childs.parent_id = a.id
                        GROUP BY ar.id,
                            rs.id,
                            u.id,
                            a.id,
                            ru.id,
                            aa.answer_id,
                            aa.image_id,
                            ah.answer_id,
                            au.answer_id,
                            u.image_id,
                            ra.level
                        ORDER BY a.created_at DESC
                        LIMIT ? OFFSET ?;
                        """,
                        REPORT_ROW_MAPPER,
                        pageSize, (pageNum - 1) * pageSize)
                .stream().toList();

        final long total = Objects
                .requireNonNull(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM answer_reports", Long.class));

        return new Pagination<>(reports, pageNum, pageSize, total);
    }

    /**
     * Retrieves a page of answer reports in the DB.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of reports per page.
     * @param filter   The filter to be applied when querying.
     * @return A list of paginated answer reports.
     */
    private Pagination<UserAnswerReport> getAnswerReportsPaginated(final long pageNum, final long pageSize,
            UserThreadJdbcDao.Filters filter) {
        final String query = String
                .format("""
                        SELECT DISTINCT ar.id AS ar_id,
                            ar.report_reason AS ar_report_reason,
                            ar.created_at AS ar_created_at,
                            rs.status AS rs_status,
                            u.id AS u_id,
                            u.email AS u_email,
                            u.image_id AS u_image_id,
                            a.id AS a_id,
                            a.thread_id AS a_thread_id,
                            a.body AS a_body,
                            a.created_at AS a_created_at,
                            ru.id AS ru_id,
                            ru.email AS ru_email,
                            ru.image_id AS ru_image_id,
                            (ah.answer_id IS NOT NULL) AS is_hidden,
                            COALESCE(COUNT(au.user_id), 0) AS vote_count,
                            ARRAY_AGG(DISTINCT aa.image_id) FILTER (
                                WHERE aa.image_id IS NOT NULL
                            ) AS attachments,
                            COALESCE(ra.level, 0) as level,
                            COALESCE(COUNT(my_childs.reply_id), 0) AS reply_count
                        FROM answer_reports ar
                            JOIN report_status rs ON ar.report_status = rs.id
                            JOIN users u ON ar.user_id = u.id
                            JOIN answers a ON ar.answer_id = a.id
                            JOIN users ru ON a.user_id = ru.id
                            LEFT JOIN answer_attachments aa ON a.id = aa.answer_id
                            LEFT JOIN answer_upvotes au ON a.id = au.answer_id
                            LEFT JOIN answer_hidden ah ON a.id = ah.answer_id
                            LEFT JOIN answer_replies ra ON ra.reply_id = a.id
                            LEFT JOIN answer_replies my_childs ON my_childs.parent_id = a.id
                        %s
                        GROUP BY ar.id,
                            rs.id,
                            u.id,
                            a.id,
                            ru.id,
                            aa.answer_id,
                            aa.image_id,
                            ah.answer_id,
                            au.answer_id,
                            u.image_id,
                            ra.level
                        ORDER BY a.created_at DESC
                        LIMIT ? OFFSET ?;
                        """, filter.getQueryFor(UserAnswer.class));

        List<UserAnswerReport> reports = jdbcTemplate
                .query(query, REPORT_ROW_MAPPER, pageSize, (pageNum - 1) * pageSize)
                .stream().toList();

        final String totalQuery = String
                .format("""
                        SELECT COUNT(*)
                        FROM answer_reports ar
                            JOIN report_status rs ON ar.report_status = rs.id
                            JOIN answers a ON ar.answer_id = a.id
                            LEFT JOIN answer_hidden ah ON a.id = ah.answer_id
                        %s
                        """, filter.getQueryFor(UserAnswer.class));

        final long total = Objects.requireNonNull(jdbcTemplate.queryForObject(totalQuery, Long.class));

        return new Pagination<>(reports, pageNum, pageSize, total);
    }

    @Override
    public Pagination<UserAnswerReport> getOpenAnswerReportsPaginated(final long pageNum, final long pageSize) {
        return getAnswerReportsPaginated(pageNum, pageSize, UserThreadJdbcDao.Filters.Open);
    }

    @Override
    public Pagination<UserAnswerReport> getApprovedAnswerReportsPaginated(final long pageNum, final long pageSize) {
        return getAnswerReportsPaginated(pageNum, pageSize, UserThreadJdbcDao.Filters.Approved);
    }

    @Override
    public Pagination<UserAnswerReport> getRejectedAnswerReportsPaginated(final long pageNum, final long pageSize) {
        return getAnswerReportsPaginated(pageNum, pageSize, UserThreadJdbcDao.Filters.Rejected);
    }

    @Override
    public Pagination<UserAnswerReport> getAllAnswerReportsPaginated(final long pageNum, final long pageSize) {
        return getAnswerReportsPaginated(pageNum, pageSize, UserThreadJdbcDao.Filters.All);
    }

    @Override
    public Optional<UserAnswerReport> getAnswerReportById(final long id) {
        return Optional.of(jdbcTemplate
                .query("""
                        SELECT ar.id AS ar_id,
                            ar.report_reason AS ar_report_reason,
                            ar.created_at AS ar_created_at,
                            rs.status AS rs_status,
                            u.id AS u_id,
                            u.email AS u_email,
                            u.image_id AS u_image_id,
                            a.id AS a_id,
                            a.thread_id AS a_thread_id,
                            a.body AS a_body,
                            a.created_at AS a_created_at,
                            ru.id AS ru_id,
                            ru.email AS ru_email,
                            ru.image_id AS ru_image_id,
                            (ah.answer_id IS NOT NULL) AS is_hidden,
                            COALESCE(COUNT(au.user_id), 0) AS vote_count,
                            ARRAY_AGG(DISTINCT aa.image_id) FILTER (
                                WHERE aa.image_id IS NOT NULL
                            ) AS attachments,
                            COALESCE(ra.level, 0) as level,
                            COALESCE(COUNT(my_childs.reply_id), 0) AS reply_count
                        FROM answer_reports ar
                            JOIN report_status rs ON ar.report_status = rs.id
                            JOIN users u ON ar.user_id = u.id
                            JOIN answers a ON ar.answer_id = a.id
                            JOIN users ru ON a.user_id = ru.id
                            LEFT JOIN answer_attachments aa ON a.id = aa.answer_id
                            LEFT JOIN answer_upvotes au ON a.id = au.answer_id
                            LEFT JOIN answer_hidden ah ON a.id = ah.answer_id
                            LEFT JOIN answer_replies ra ON ra.reply_id = a.id
                            LEFT JOIN answer_replies my_childs ON my_childs.parent_id = a.id
                        WHERE ar.id = ?
                        GROUP BY ar.id,
                            rs.id,
                            u.id,
                            a.id,
                            ru.id,
                            aa.answer_id,
                            aa.image_id,
                            ah.answer_id,
                            au.answer_id,
                            u.id,
                            ra.level;
                        """,
                        REPORT_ROW_MAPPER, id)
                .getFirst());
    }

    @Override
    public Pagination<UserAnswerReport> getAnswerReportsToUserIdPaginated(final long userId, final int pageNum,
            final int pageSize) {
        List<UserAnswerReport> reports = jdbcTemplate
                .query("""
                        SELECT ar.id AS ar_id,
                            ar.report_reason AS ar_report_reason,
                            ar.created_at AS ar_created_at,
                            rs.status AS rs_status,
                            u.id AS u_id,
                            u.email AS u_email,
                            u.image_id AS u_image_id,
                            a.id AS a_id,
                            a.thread_id AS a_thread_id,
                            a.body AS a_body,
                            a.created_at AS a_created_at,
                            ru.id AS ru_id,
                            ru.email AS ru_email,
                            ru.image_id AS ru_image_id,
                            (ah.answer_id IS NOT NULL) AS is_hidden,
                            COALESCE(COUNT(au.user_id), 0) AS vote_count,
                            ARRAY_AGG(DISTINCT aa.image_id) FILTER (
                                WHERE aa.image_id IS NOT NULL
                            ) AS attachments,
                            COALESCE(ra.level, 0) as level,
                            COALESCE(COUNT(my_childs.reply_id), 0) AS reply_count
                        FROM answer_reports ar
                            JOIN report_status rs ON ar.report_status = rs.id
                            JOIN users u ON ar.user_id = u.id
                            JOIN answers a ON ar.answer_id = a.id
                            JOIN users ru ON a.user_id = ru.id
                            LEFT JOIN answer_attachments aa ON a.id = aa.answer_id
                            LEFT JOIN answer_upvotes au ON a.id = au.answer_id
                            LEFT JOIN answer_hidden ah ON a.id = ah.answer_id
                            LEFT JOIN answer_replies ra ON ra.reply_id = a.id
                            LEFT JOIN answer_replies my_childs ON my_childs.parent_id = a.id
                        WHERE ru.id = ?
                        GROUP BY ar.id,
                            rs.id,
                            u.id,
                            a.id,
                            ru.id,
                            aa.image_id,
                            ah.answer_id,
                            au.answer_id,
                            u.image_id,
                            ra.level
                        ORDER BY a.created_at DESC
                        LIMIT ? OFFSET ?;
                        """,
                        REPORT_ROW_MAPPER,
                        userId, pageSize, (pageNum - 1) * pageSize)
                .stream().toList();

        final long total = Objects
                .requireNonNull(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM answer_reports ar " +
                        "JOIN answers a ON ar.answer_id = a.id " +
                        "WHERE a.user_id = ?", Long.class, userId));

        return new Pagination<>(reports, pageNum, pageSize, total);
    }

    @Override
    public void hideAnswerById(final long answerId) {
        try {
            hiddenJdbcInsert.execute(Map.of("answer_id", answerId));
        } catch (DataIntegrityViolationException e) {
            throw new InvalidEntryException("Answer is already hidden!", e);
        }
    }

    @Override
    public void unhideAnswerById(final long answerId) {
        jdbcTemplate.update("DELETE FROM answer_hidden WHERE answer_id = ?", answerId);
    }

    @Override
    public void setReportStatus(UserAnswerReport userAnswerReport, ReportStatus status) {
        final long status_id = Objects.requireNonNull(jdbcTemplate
                .queryForObject("SELECT id FROM report_status WHERE status LIKE ?", long.class, status.toString()));

        jdbcTemplate.update("UPDATE answer_reports SET report_status = ? WHERE id = ?", status_id,
                userAnswerReport.getId());
    }

    private enum Orders {
        CreatedAtAsc(asc("a.created_at")),
        CreatedAtDesc(desc("a.created_at")),
        VotesAsc(asc("vote_count")),
        VotesDesc(desc("vote_count"));

        final String query;

        Orders(final String query) {
            this.query = query;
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
            return query;
        }
    }
}
