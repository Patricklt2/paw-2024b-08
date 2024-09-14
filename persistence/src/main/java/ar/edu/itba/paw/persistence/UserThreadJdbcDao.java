package ar.edu.itba.paw.persistence;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import javax.sql.DataSource;

import ar.edu.itba.paw.models.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import ar.edu.itba.paw.models.exceptions.InvalidEntryException;

@Repository
public class UserThreadJdbcDao implements UserThreadDao {
    private final JdbcTemplate jdbcTemplate;

    private final SimpleJdbcInsert jdbcInsert;
    private final SimpleJdbcInsert closedTJdbcInsert;
    private final SimpleJdbcInsert tagsJdbcInsert;
    private final SimpleJdbcInsert attachmentsJdbcInsert;

    private static final RowMapper<UserThread> ROW_MAPPER = (rs, rowNum) -> new UserThread(
            rs.getLong("id"),
            new UserWithoutRoles(rs.getLong("user_id"),
                    rs.getString("email")),
            rs.getString("title"),
            rs.getString("body"),
            rs.getTimestamp("created_at"),
            rs.getLong("correct"),
            rs.getBoolean("is_closed"),
            rs.getLong("answer_count"));

    public UserThreadJdbcDao(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);

        jdbcInsert = new SimpleJdbcInsert(ds).withTableName("threads").usingGeneratedKeyColumns("id", "created_at");
        closedTJdbcInsert = new SimpleJdbcInsert(ds).withTableName("closed_threads");
        tagsJdbcInsert = new SimpleJdbcInsert(ds).withTableName("thread_tags");
        attachmentsJdbcInsert = new SimpleJdbcInsert(ds).withTableName("thread_attachments");
    }

    @Override
    public UserThread create(UserWithoutRoles user, String title, String body, List<Tag> tags,
            List<Image> attachments) {
        Map<String, Object> data = Map.of("user_id", user.getId(), "title", title, "body", body);

        long id;
        try {
            id = ((Number) Objects.requireNonNull(jdbcInsert.executeAndReturnKeyHolder(data).getKeys()).get("id"))
                    .longValue();
        } catch (DataIntegrityViolationException e) {
            // I _think_ that's the only possible reason for a
            // DataIntegrityViolationException here
            throw new InvalidEntryException("User doesn't exists", e);
        } catch (NullPointerException e) {
            throw new IllegalStateException("Unexpected error creating thread (KeyHolder is null)", e);
        }

        Timestamp createdAt = new Timestamp(System.currentTimeMillis());

        try {
            tags.forEach(tag -> {
                Map<String, Long> tagData = Map.of("thread_id", id, "tag_id", tag.getId());
                tagsJdbcInsert.execute(tagData);
            });
        } catch (DataIntegrityViolationException e) {
            throw new InvalidEntryException("Tags not found in DB", e);
        }

        try {
            attachments.forEach(attch -> {
                Map<String, Long> imageData = Map.of("thread_id", id, "image_id", attch.getId());
                attachmentsJdbcInsert.execute(imageData);
            });
        } catch (DataIntegrityViolationException e) {
            throw new InvalidEntryException("Attachment not found in DB", e);
        }

        UserThread ut = new UserThread(id, user, title, body, createdAt, null);
        ut.setTags(tags);
        ut.setAttachments(attachments.stream().map(Image::getId).toList());

        return ut;
    }

    @Override
    public Pagination<UserThread> getPaginated(final int pageNum, final int pageSize) {
        final List<UserThread> uts = jdbcTemplate.query(
                "SELECT t.*, u.email, (tc.thread_id IS NOT NULL) AS is_closed, COUNT(a.id) AS answer_count " +
                        "FROM threads t " +
                        "JOIN users u ON t.user_id = u.id " +
                        "LEFT JOIN thread_closed tc ON t.id = tc.thread_id " +
                        "LEFT JOIN answers a ON t.id = a.thread_id " +
                        "GROUP BY t.id, u.email, tc.thread_id, t.created_at " +
                        "ORDER BY t.created_at DESC LIMIT ? OFFSET ?",
                ROW_MAPPER, pageSize, (pageNum - 1) * pageSize)
                .stream().map(this::searchAttributes).toList();

        final long total = Objects.requireNonNull(jdbcTemplate.queryForObject("SELECT COUNT(*) " +
                "FROM threads", Long.class));

        return new Pagination<>(uts, pageNum, pageSize, total);
    }

    @Override
    public Optional<UserThread> findById(long id) {
        final Optional<UserThread> ut = jdbcTemplate
                .query("SELECT t.*, u.email, (tc.thread_id IS NOT NULL) AS is_closed, COUNT(a.id) AS answer_count " +
                            "FROM threads t " +
                            "JOIN users u ON t.user_id = u.id " +
                            "LEFT JOIN thread_closed tc ON t.id = tc.thread_id " +
                            "LEFT JOIN answers a ON t.id = a.thread_id " +
                            "WHERE t.id = ? " +
                            "GROUP BY t.id, u.email, tc.thread_id", ROW_MAPPER,
                        id)
                .stream()
                .findFirst();

        ut.ifPresent(this::searchAttributes);

        return ut;
    }

    @Override
    public Pagination<UserThread> findByUserIdPaginated(final long id, final int pageNum, final int pageSize) {
        final List<UserThread> uts = jdbcTemplate.query(
                "SELECT t.*, u.email, (tc.thread_id IS NOT NULL) AS is_closed, COUNT(a.id) AS answer_count " +
                        "FROM threads t " +
                        "JOIN users u ON t.user_id = u.id " +
                        "LEFT JOIN thread_closed tc ON t.id = tc.thread_id " +
                        "LEFT JOIN answers a ON t.id = a.thread_id " +
                        "WHERE t.user_id = ? " +
                        "GROUP BY t.id, u.email, tc.thread_id " +
                        "LIMIT ? OFFSET ? ",
                ROW_MAPPER, id, pageSize, (pageNum - 1) * pageSize).stream().map(this::searchAttributes).toList();

        final long total = Objects.requireNonNull(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM threads " +
                "WHERE user_id = ?", Long.class, id));

        return new Pagination<>(uts, pageNum, pageSize, total);
    }

    @Override
    public Pagination<UserThread> findByTagsIdsPaginated(final List<Long> tags, final int pageNum, final int pageSize) {
        if (tags.isEmpty()) {
            throw new IllegalArgumentException("Empty tags list");
        }

        // PAIN
        final String tags_rows = String.join(",",
                new ArrayList<>(Collections.nCopies(tags.size(), "(CAST(? AS BIGINT))")));

        final String sql = String.format("SELECT t.*, u.email, (tc.thread_id IS NOT NULL) AS is_closed, COUNT(a.id) AS answer_count " +
                "FROM threads t " +
                "JOIN users u ON t.user_id = u.id " +
                "JOIN thread_tags tt ON t.id = tt.thread_id " +
                "LEFT JOIN thread_closed tc ON t.id = tc.thread_id " +
                "LEFT JOIN answers a ON t.id = a.thread_id " +
                "WHERE tt.tag_id IN (SELECT tag_id FROM (VALUES %s) AS v(tag_id)) " +
                "GROUP BY t.id, u.email, tc.thread_id, t.created_at " +
                "ORDER BY t.created_at DESC " +
                "LIMIT ? OFFSET ?", tags_rows);

        List<Long> args = new ArrayList<>(tags);
        args.add(Integer.valueOf(pageSize).longValue());
        args.add(Integer.valueOf((pageNum - 1) * pageSize).longValue());

        final List<UserThread> uts = jdbcTemplate.query(
                sql,
                ROW_MAPPER,
                args.toArray())
                .stream()
                .map(this::searchAttributes)
                .toList();

        final String countSql = String.format("SELECT COUNT(*) " +
                "FROM threads t " +
                "JOIN thread_tags tt ON t.id = tt.thread_id " +
                "WHERE tt.tag_id IN (SELECT tag_id FROM (VALUES %s) AS v(tag_id)) ", tags_rows);

        final long total = jdbcTemplate.query(
                countSql,
                (rs, rowNum) -> rs.getLong(1),
                tags.toArray())
                .getFirst();

        return new Pagination<>(uts, pageNum, pageSize, total);
    }

    @Override
    public List<SearchHit> searchByText(final String queryText, final boolean requireAllTerms) {
        String processedQueryStr = queryText.toLowerCase().toLowerCase().trim()
                .replaceAll("[^a-zA-Z0-9\\s]", "");

        if (requireAllTerms) {
            processedQueryStr = processedQueryStr
                    .replaceAll("\\s+", ":* | ") + ":*";
        } else {
            processedQueryStr = processedQueryStr
                    .replaceAll("\\s+", ":* & ") + ":*";
        }

        return jdbcTemplate.query(
                "SELECT t.*, u.email, (tc.thread_id IS NOT NULL) AS is_closed, COUNT(a.id) AS answer_count, " +
                        "ts_rank_cd(to_tsvector('english', t.title || ' ' || t.body), to_tsquery('english', ?)) AS rank " +
                        "FROM threads t " +
                        "JOIN users u ON t.user_id = u.id " +
                        "LEFT JOIN thread_closed tc ON t.id = tc.thread_id " +
                        "LEFT JOIN answers a ON t.id = a.thread_id " +
                        "WHERE to_tsquery('english', ?) @@ to_tsvector('english', t.title || ' ' || t.body)" +
                        "GROUP BY tc.thread_id, t.id, u.email " +
                        "ORDER BY rank DESC " +
                        "LIMIT 10;",
                (rs, rowNum) -> new SearchHit(new UserThread(
                        rs.getLong("id"),
                        new UserWithoutRoles(rs.getLong("user_id"), rs.getString("email")),
                        rs.getString("title"),
                        rs.getString("body"),
                        rs.getTimestamp("created_at"),
                        rs.getLong("correct"),
                        rs.getBoolean("is_closed"),
                        rs.getLong("answer_count")),
                        rs.getDouble("RANK")),
                processedQueryStr, processedQueryStr);
    }

    @Override
    public void markCorrect(UserThread thread, UserAnswer answer) {
        jdbcTemplate.update("UPDATE threads SET correct = ? WHERE id = ?", answer.getId(), thread.getId());
    }

    private UserThread searchAttributes(UserThread ut) {
        List<Tag> tags = jdbcTemplate.query(
                "SELECT * FROM tags WHERE id IN (SELECT tag_id FROM thread_tags WHERE thread_id = ?)",
                (rs, rowNum) -> new Tag(rs.getLong("id"), rs.getString("tag")), ut.getId());
        ut.setTags(tags);

        List<Long> attachments = jdbcTemplate.query(
                "SELECT image_id FROM thread_attachments WHERE thread_id = ?",
                (rs, rowNum) -> rs.getLong("image_id"), ut.getId());
        ut.setAttachments(attachments);

        return ut;
    }

    @Override
    public void deleteByThreadId(final long threadId) {
        jdbcTemplate.update("DELETE FROM threads WHERE id = ?", threadId);
    }

    @Override
    public void closeThreadById(final long threadId) {
        try {
            closedTJdbcInsert.execute(Map.of("thread_id", threadId));
        } catch (DataIntegrityViolationException e) {
            throw new InvalidEntryException("Thread is already closed!", e);
        }
    }
}
