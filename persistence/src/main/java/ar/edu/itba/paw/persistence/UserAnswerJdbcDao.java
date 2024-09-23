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

    private static final RowMapper<UserAnswer> ROW_MAPPER = (rs, rowNum) -> {
        final Array attachmentsArray = rs.getArray("attachments");
        final List<Long> attachments = Objects.isNull(attachmentsArray)
                ? List.of()
                // Please, don't ask
                : Arrays.asList((Object[]) attachmentsArray.getArray()).stream().map(o -> (Long) o).toList();

        return new UserAnswer(
                rs.getLong("id"),
                new UserWithoutRoles(rs.getLong("user_id"), rs.getString("email")),
                rs.getLong("thread_id"),
                rs.getString("body"),
                rs.getTimestamp("created_at"),
                attachments,
                rs.getLong("vote_count"));
    };

    private static final RowMapper<Report> REPORT_ROW_MAPPER = (rs, rownum) -> new Report(rs.getLong("id"),
            rs.getLong("user_id"),
            rs.getLong("thread_id"),
            rs.getLong("reported_id"),
            "THREAD",
            rs.getString("report_reason"),
            rs.getTimestamp("created_at"),
            rs.getString("status"));

    public UserAnswerJdbcDao(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        jdbcInsert = new SimpleJdbcInsert(ds).withTableName("answers").usingGeneratedKeyColumns("id", "created_at");

        reportsJdbcInsert = new SimpleJdbcInsert(ds).withTableName("answer_reports").usingGeneratedKeyColumns("id");
        votesJdbcInsert = new SimpleJdbcInsert(ds).withTableName("answer_upvotes");
        attachmentsJdbcInsert = new SimpleJdbcInsert(ds).withTableName("answer_attachments");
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

        UserAnswer ua = new UserAnswer(id, user, thread.getId(), answer, createdAt,
                attachments.stream().map(Image::getId).toList());

        return ua;
    }

    @Override
    public Optional<UserAnswer> findById(final long id) {
        return jdbcTemplate
                .query("""
                        SELECT a.*,
                            u.email,
                            COALESCE(COUNT(au.answer_id), 0) AS vote_count,
                            ARRAY_AGG(aa.image_id) FILTER (WHERE aa.image_id IS NOT NULL) AS attachments
                        FROM answers a
                            JOIN users u ON a.user_id = u.id
                            LEFT JOIN answer_upvotes au ON au.answer_id = a.id
                            LEFT JOIN answer_attachments aa ON aa.answer_id = a.id
                        WHERE a.id = ?
                        GROUP BY a.id,
                            u.email;
                        """,
                        ROW_MAPPER, id)
                .stream().findFirst();
    }

    @Override
    public Pagination<UserAnswer> findByThreadIdPaginated(final long threadId, final int pageNum, final int pageSize) {
        List<UserAnswer> answers = jdbcTemplate
                .query("""
                        SELECT a.*,
                            u.email,
                            COALESCE(COUNT(au.answer_id), 0) AS vote_count,
                            ARRAY_AGG(aa.image_id) FILTER (WHERE aa.image_id IS NOT NULL) AS attachments
                        FROM answers a
                            JOIN users u ON a.user_id = u.id
                            LEFT JOIN answer_upvotes au ON au.answer_id = a.id
                            LEFT JOIN answer_attachments aa ON a.id = aa.answer_id
                        WHERE a.thread_id = ?
                        GROUP BY a.id,
                            a.created_at,
                            u.email
                        ORDER BY vote_count DESC,
                            a.created_at DESC
                        LIMIT ? OFFSET ?;
                        """,
                        ROW_MAPPER, threadId, pageSize, (pageNum - 1) * pageSize);

        long total = Objects
                .requireNonNull(jdbcTemplate.queryForObject("SELECT count(*) FROM answers WHERE thread_id = ?",
                        Long.class, threadId));

        return new Pagination<>(answers, pageNum, pageSize, total);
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
        return jdbcTemplate.query("SELECT EXISTS(SELECT 1 FROM answers WHERE thread_id = ? AND user_id = ?) AS value",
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
                            COALESCE(COUNT(au.answer_id), 0) AS vote_count,
                            ARRAY_AGG(aa.image_id) FILTER (WHERE aa.image_id IS NOT NULL) AS attachments
                        FROM answer_upvotes au
                            JOIN answers a ON au.answer_id = a.id
                            JOIN users u ON a.user_id = u.id
                            LEFT JOIN answer_attachments aa ON a.id = aa.answer_id
                        WHERE au.user_id = ?
                            AND a.thread_id = ?
                        GROUP BY a.id,
                            a.created_at,
                            u.email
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
    public Report reportUserAnswer(final long answerId, final long userId, final long reportedId, final String reportReason){
        Map<String, Object> data = Map.of("user_id", userId, "answer_id", answerId, "reported_id", reportedId, "report_reason", reportReason);

        long id;
        try {
            id = ((Number) Objects.requireNonNull(reportsJdbcInsert.executeAndReturnKeyHolder(data).getKeys()).get("id"))
                    .longValue();
        } catch (DataIntegrityViolationException e) {
            throw new InvalidEntryException("Answer, User, or reported User doesn't exist", e);
        }

        Timestamp createdAt = new Timestamp(System.currentTimeMillis());
        // TODO : Cambiar reportType y reportStatus a enums
        return new Report(id, userId, answerId, reportedId,"ANSWER", reportReason, createdAt,"OPEN");
    }

    @Override
    public Pagination<Report> getAnswerReports(final long pageNum, final long pageSize){
        List<Report> reports = jdbcTemplate.query("SELECT * FROM answer_reports tr " +
                        "LEFT JOIN report_status rs ON tr.report_status = rs.id LIMIT ? OFFSET ?",
                REPORT_ROW_MAPPER,
                pageSize, (pageNum - 1) * pageSize).stream().toList();

        final long total = Objects.requireNonNull(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM answer_reports", Long.class));

        return new Pagination<>(reports, pageNum, pageSize, total);
    }

    @Override
    public Optional<Report> getAnswerReportById(final long id){
        return Optional.of(jdbcTemplate.query("SELECT * FROM answer_reports ar " +
                "LEFT JOIN report_status rs ON ar.report_status = rs.id " +
                "WHERE ar.id = ? ", REPORT_ROW_MAPPER, id).getFirst());
    }

    @Override
    public Pagination<Report> getAnswerReportsByUserIdPaginated(final long userId, final int pageNum, final int pageSize){
        List<Report> reports = jdbcTemplate.query("SELECT * FROM answer_reports ar " +
                        "LEFT JOIN report_status rs ON ar.report_status = rs.id WHERE ar.reported_id = ? LIMIT ? OFFSET ?",
                REPORT_ROW_MAPPER,
                userId, pageSize, (pageNum - 1) * pageSize).stream().toList();

        final long total = Objects.requireNonNull(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM answer_reports ar WHERE ar.reported_id = ?", Long.class, userId));

        return new Pagination<>(reports, pageNum, pageSize, total);
    }
}
