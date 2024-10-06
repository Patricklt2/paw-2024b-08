package ar.edu.itba.paw.persistence;

import java.sql.Array;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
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
    private final SimpleJdbcInsert reportsJdbcInsert;
    private final SimpleJdbcInsert hiddenJdbcInsert;

    private static final RowMapper<UserThread> ROW_MAPPER = (rs, rowNum) -> {
        final Array tagsArray = rs.getArray("tags");
        final List<Tag> tags = Objects.isNull(tagsArray)
                ? List.of()
                // Please, don't ask
                : Arrays.stream((Object[]) tagsArray.getArray()).map(o -> {
                    final String[] parts = ((String) o).split(":");
                    return new Tag(Long.parseLong(parts[0]), parts[1]);
                }).toList();

        final Array attachmentsArray = rs.getArray("attachments");
        final List<Long> attachments = Objects.isNull(attachmentsArray)
                ? List.of()
                // Please, don't ask
                : Arrays.stream((Object[]) attachmentsArray.getArray()).map(o -> (Long) o).toList();

        return new UserThread(
                rs.getLong("id"),
                new UserWithoutRoles(rs.getLong("user_id"),
                        rs.getString("email"),
                        rs.getLong("image_id")),
                rs.getString("title"),
                rs.getString("body"),
                rs.getTimestamp("created_at"),
                rs.getLong("correct"),
                rs.getBoolean("is_closed"),
                rs.getLong("answer_count"),
                tags,
                attachments,
                rs.getBoolean("is_hidden"));
    };

    private static final RowMapper<UserThreadReport> REPORT_ROW_MAPPER = (rs, rownum) -> {
        final Array tagsArray = rs.getArray("tags");
        final List<Tag> tags = Objects.isNull(tagsArray)
                ? List.of()
                // Please, don't ask
                : Arrays.stream((Object[]) tagsArray.getArray()).map(o -> {
                    final String[] parts = ((String) o).split(":");
                    return new Tag(Long.parseLong(parts[0]), parts[1]);
                }).toList();

        final Array attachmentsArray = rs.getArray("attachments");
        final List<Long> attachments = Objects.isNull(attachmentsArray)
                ? List.of()
                // Please, don't ask
                : Arrays.stream((Object[]) attachmentsArray.getArray()).map(o -> (Long) o).toList();

        return new UserThreadReport(rs.getLong("tr_id"),
                new UserWithoutRoles(rs.getLong("u_id"),
                        rs.getString("u_email"),
                        rs.getLong("u_image_id")),
                new UserThread(rs.getLong("t_id"),
                        new UserWithoutRoles(rs.getLong("ru_id"),
                                rs.getString("ru_email"),
                                rs.getLong("ru_image_id")),
                        rs.getString("t_title"),
                        rs.getString("t_body"),
                        rs.getTimestamp("t_created_at"),
                        rs.getLong("t_correct"),
                        rs.getBoolean("is_closed"),
                        rs.getLong("answer_count"),
                        tags, attachments,
                        rs.getBoolean("is_hidden")),
                rs.getString("tr_report_reason"),
                rs.getTimestamp("tr_created_at"),
                ReportStatus.valueOf(rs.getString("rs_status")));
    };

    public UserThreadJdbcDao(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);

        jdbcInsert = new SimpleJdbcInsert(ds).withTableName("threads").usingGeneratedKeyColumns("id", "created_at");
        closedTJdbcInsert = new SimpleJdbcInsert(ds).withTableName("thread_closed");
        tagsJdbcInsert = new SimpleJdbcInsert(ds).withTableName("thread_tags");
        attachmentsJdbcInsert = new SimpleJdbcInsert(ds).withTableName("thread_attachments");
        reportsJdbcInsert = new SimpleJdbcInsert(ds).withTableName("thread_reports").usingGeneratedKeyColumns("id");
        hiddenJdbcInsert = new SimpleJdbcInsert(ds).withTableName("thread_hidden");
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
    @Deprecated(forRemoval = true)
    public Pagination<UserThread> getPaginated(final int pageNum, final int pageSize) {
        final List<UserThread> uts = jdbcTemplate
                .query("""
                        SELECT t.*,
                            u.email,
                            u.image_id,
                            (tc.thread_id IS NOT NULL) AS is_closed,
                            (th.thread_id IS NOT NULL) AS is_hidden,
                            COUNT(DISTINCT a.id) AS answer_count,
                            ARRAY_AGG(DISTINCT t2.id || ':' || t2.tag) FILTER (WHERE t2.tag IS NOT NULL) AS tags,
                            ARRAY_AGG(DISTINCT ta.image_id) FILTER (WHERE ta.image_id IS NOT NULL) AS attachments
                        FROM threads t
                            JOIN users u ON t.user_id = u.id
                            LEFT JOIN thread_closed tc ON t.id = tc.thread_id
                            LEFT JOIN thread_hidden th ON t.id = th.thread_id
                            LEFT JOIN answers a ON t.id = a.thread_id
                            LEFT JOIN thread_tags tt ON t.id = tt.thread_id
                            LEFT JOIN tags t2 ON tt.tag_id = t2.id
                            LEFT JOIN thread_attachments ta ON t.id = ta.thread_id
                        WHERE th.thread_id IS NULL
                        GROUP BY t.id,
                            u.email,
                            tc.thread_id,
                            th.thread_id,
                            u.image_id
                        ORDER BY t.created_at DESC
                        LIMIT ? OFFSET ?;
                        """,
                        ROW_MAPPER, pageSize, (pageNum - 1) * pageSize)
                .stream().toList();

        final long total = Objects
                .requireNonNull(jdbcTemplate.queryForObject(
                        "SELECT COUNT(*) FROM threads t WHERE t.id NOT IN (SELECT thread_id FROM thread_hidden)",
                        Long.class));

        return new Pagination<>(uts, pageNum, pageSize, total);
    }

    /**
     * Retrieves a page of the most recent threads in the DB
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @param order    Order to be sorted by.
     * @return A list of paginated threads in the specified page.
     */
    private Pagination<UserThread> getPaginatedSorted(final int pageNum, final int pageSize, Orders order) {
        final String query = String.format("""
                SELECT t.*,
                    u.email,
                    u.image_id,
                    (tc.thread_id IS NOT NULL) AS is_closed,
                    (th.thread_id IS NOT NULL) AS is_hidden,
                    COUNT(DISTINCT a.id) AS answer_count,
                    ARRAY_AGG(DISTINCT t2.id || ':' || t2.tag) FILTER (WHERE t2.tag IS NOT NULL) AS tags,
                    ARRAY_AGG(DISTINCT ta.image_id) FILTER (WHERE ta.image_id IS NOT NULL) AS attachments
                FROM threads t
                    JOIN users u ON t.user_id = u.id
                    LEFT JOIN thread_closed tc ON t.id = tc.thread_id
                    LEFT JOIN thread_hidden th ON t.id = th.thread_id
                    LEFT JOIN answers a ON t.id = a.thread_id
                    LEFT JOIN thread_tags tt ON t.id = tt.thread_id
                    LEFT JOIN tags t2 ON tt.tag_id = t2.id
                    LEFT JOIN thread_attachments ta ON t.id = ta.thread_id
                WHERE th.thread_id IS NULL
                GROUP BY t.id,
                    u.email,
                    tc.thread_id,
                    th.thread_id
                %s
                LIMIT ? OFFSET ?;
                """, order);

        final List<UserThread> uts = jdbcTemplate
                .query(query,
                        ROW_MAPPER, pageSize, (pageNum - 1) * pageSize)
                .stream().toList();

        final long total = Objects
                .requireNonNull(jdbcTemplate.queryForObject(
                        "SELECT COUNT(*) FROM threads t WHERE t.id NOT IN (SELECT thread_id FROM thread_hidden)",
                        Long.class));

        return new Pagination<>(uts, pageNum, pageSize, total);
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
    public Optional<UserThread> findById(long id) {

        return jdbcTemplate
                .query("""
                        SELECT t.*,
                            u.email,
                            u.image_id,
                            (tc.thread_id IS NOT NULL) AS is_closed,
                            (th.thread_id IS NOT NULL) AS is_hidden,
                            COUNT(DISTINCT a.id) AS answer_count,
                            ARRAY_AGG(DISTINCT t2.id || ':' || t2.tag) FILTER (WHERE t2.tag IS NOT NULL) AS tags,
                            ARRAY_AGG(DISTINCT ta.image_id) FILTER (WHERE ta.image_id IS NOT NULL) AS attachments
                        FROM threads t
                            JOIN users u ON t.user_id = u.id
                            LEFT JOIN thread_closed tc ON t.id = tc.thread_id
                            LEFT JOIN thread_hidden th ON t.id = th.thread_id
                            LEFT JOIN answers a ON t.id = a.thread_id
                            LEFT JOIN thread_tags tt ON t.id = tt.thread_id
                            LEFT JOIN tags t2 ON tt.tag_id = t2.id
                            LEFT JOIN thread_attachments ta ON t.id = ta.thread_id
                        WHERE t.id = ?
                        GROUP BY t.id,
                            u.email,
                            tc.thread_id,
                            th.thread_id,
                            u.image_id;
                        """, ROW_MAPPER, id)
                .stream()
                .findFirst();
    }

    @Override
    @Deprecated(forRemoval = true)
    public Pagination<UserThread> findByUserIdPaginated(final long id, final int pageNum, final int pageSize) {
        final List<UserThread> uts = jdbcTemplate
                .query("""
                        SELECT t.*,
                            u.email,
                            u.image_id,
                            (tc.thread_id IS NOT NULL) AS is_closed,
                            (th.thread_id IS NOT NULL) AS is_hidden,
                            COUNT(DISTINCT a.id) AS answer_count,
                            ARRAY_AGG(DISTINCT t2.id || ':' || t2.tag) FILTER (WHERE t2.tag IS NOT NULL) AS tags,
                            ARRAY_AGG(DISTINCT ta.image_id) FILTER (WHERE ta.image_id IS NOT NULL) AS attachments
                        FROM threads t
                            JOIN users u ON t.user_id = u.id
                            LEFT JOIN thread_closed tc ON t.id = tc.thread_id
                            LEFT JOIN thread_hidden th ON t.id = th.thread_id
                            LEFT JOIN answers a ON t.id = a.thread_id
                            LEFT JOIN thread_tags tt ON t.id = tt.thread_id
                            LEFT JOIN tags t2 ON tt.tag_id = t2.id
                            LEFT JOIN thread_attachments ta ON t.id = ta.thread_id
                        WHERE t.user_id = ? AND th.thread_id IS NULL
                        GROUP BY t.id,
                            u.email,
                            tc.thread_id,
                            th.thread_id,
                            u.image_id
                        LIMIT ? OFFSET ?;
                        """,
                        ROW_MAPPER, id, pageSize, (pageNum - 1) * pageSize)
                .stream().toList();

        final long total = Objects.requireNonNull(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM threads t WHERE t.user_id = ? AND t.id NOT IN (SELECT thread_id FROM thread_hidden)",
                Long.class, id));

        return new Pagination<>(uts, pageNum, pageSize, total);
    }

    /**
     * Retrieve the threads by the user's id in the DB
     *
     * @param id       The user's id to search for.
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of threads per page.
     * @param order    Order to be sorted by.
     * @return A list of paginated threads that the user has created.
     */
    private Pagination<UserThread> findByUserIdPaginatedSorted(final long id, final int pageNum, final int pageSize,
            Orders order) {
        final String query = String.format("""
                SELECT t.*,
                    u.email,
                    u.image_id,
                    (tc.thread_id IS NOT NULL) AS is_closed,
                    (th.thread_id IS NOT NULL) AS is_hidden,
                    COUNT(DISTINCT a.id) AS answer_count,
                    ARRAY_AGG(DISTINCT t2.id || ':' || t2.tag) FILTER (WHERE t2.tag IS NOT NULL) AS tags,
                    ARRAY_AGG(DISTINCT ta.image_id) FILTER (WHERE ta.image_id IS NOT NULL) AS attachments
                FROM threads t
                    JOIN users u ON t.user_id = u.id
                    LEFT JOIN thread_closed tc ON t.id = tc.thread_id
                    LEFT JOIN thread_hidden th ON t.id = th.thread_id
                    LEFT JOIN answers a ON t.id = a.thread_id
                    LEFT JOIN thread_tags tt ON t.id = tt.thread_id
                    LEFT JOIN tags t2 ON tt.tag_id = t2.id
                    LEFT JOIN thread_attachments ta ON t.id = ta.thread_id
                WHERE t.user_id = ? AND th.thread_id IS NULL
                GROUP BY t.id,
                    u.email,
                    tc.thread_id,
                    th.thread_id,
                    u.image_id
                %s
                LIMIT ? OFFSET ?;
                """, order);

        final List<UserThread> uts = jdbcTemplate
                .query(query,
                        ROW_MAPPER, id, pageSize, (pageNum - 1) * pageSize)
                .stream().toList();

        final long total = Objects.requireNonNull(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM threads t WHERE t.user_id = ? AND t.id NOT IN (SELECT thread_id FROM thread_hidden)",
                Long.class, id));

        return new Pagination<>(uts, pageNum, pageSize, total);
    }

    @Override
    public Pagination<UserThread> findByUserIdPaginatedCreatedAtAsc(final long id, final int pageNum,
            final int pageSize) {
        return findByUserIdPaginatedSorted(id, pageNum, pageSize, Orders.CreatedAtAsc);
    }

    @Override
    public Pagination<UserThread> findByUserIdPaginatedCreatedAtDesc(final long id, final int pageNum,
            final int pageSize) {
        return findByUserIdPaginatedSorted(id, pageNum, pageSize, Orders.CreatedAtDesc);
    }

    @Override
    public Pagination<UserThread> findByUserIdPaginatedAnswerCountAsc(final long id, final int pageNum,
            final int pageSize) {
        return findByUserIdPaginatedSorted(id, pageNum, pageSize, Orders.AnswerCountAsc);
    }

    @Override
    public Pagination<UserThread> findByUserIdPaginatedAnswerCountDesc(final long id, final int pageNum,
            final int pageSize) {
        return findByUserIdPaginatedSorted(id, pageNum, pageSize, Orders.AnswerCountDesc);
    }

    @Override
    @Deprecated(forRemoval = true)
    public Pagination<UserThread> findByTagsIdsPaginated(final List<Long> tags, final int pageNum, final int pageSize) {
        if (tags.isEmpty()) {
            throw new IllegalArgumentException("Empty tags list");
        }

        // PAIN
        final String tags_rows = String.join(",",
                new ArrayList<>(Collections.nCopies(tags.size(), "(CAST(? AS BIGINT))")));

        final String sql = String
                .format("""
                        SELECT t.*,
                            u.email,
                            u.image_id,
                            (tc.thread_id IS NOT NULL) AS is_closed,
                            (th.thread_id IS NOT NULL) AS is_hidden,
                            COUNT(DISTINCT a.id) AS answer_count,
                            ARRAY_AGG(DISTINCT t2.id || ':' || t2.tag) FILTER (WHERE t2.tag IS NOT NULL) AS tags,
                            ARRAY_AGG(DISTINCT ta.image_id) FILTER (WHERE ta.image_id IS NOT NULL) AS attachments
                        FROM threads t
                            JOIN users u ON t.user_id = u.id
                            LEFT JOIN thread_closed tc ON t.id = tc.thread_id
                            LEFT JOIN thread_hidden th ON t.id = th.thread_id
                            LEFT JOIN answers a ON t.id = a.thread_id
                            LEFT JOIN thread_tags tt ON t.id = tt.thread_id
                            LEFT JOIN tags t2 ON tt.tag_id = t2.id
                            LEFT JOIN thread_attachments ta ON t.id = ta.thread_id
                        GROUP BY t.id,
                            u.id,
                            tc.thread_id,
                            th.thread_id,
                            u.image_id
                        HAVING th.thread_id IS NULL AND ARRAY_AGG(DISTINCT tt.tag_id) && ARRAY [%s]
                        ORDER BY t.created_at DESC
                        LIMIT ? OFFSET ?;
                        """, tags_rows);

        List<Long> args = new ArrayList<>(tags);
        args.add(Integer.valueOf(pageSize).longValue());
        args.add(Integer.valueOf((pageNum - 1) * pageSize).longValue());

        final List<UserThread> uts = jdbcTemplate.query(sql, ROW_MAPPER, args.toArray())
                .stream()
                .toList();

        final String countSql = String
                .format("""
                        SELECT COUNT(*)
                        FROM threads t
                            JOIN thread_tags tt ON t.id = tt.thread_id
                            LEFT JOIN thread_hidden th ON t.id = th.thread_id
                        WHERE tt.tag_id IN (
                                SELECT tag_id
                                FROM (VALUES %s) AS v(tag_id)
                            ) AND th.thread_id IS NULL;
                        """, tags_rows);

        final long total = Objects.requireNonNull(jdbcTemplate.queryForObject(countSql, Long.class, tags.toArray()));

        return new Pagination<>(uts, pageNum, pageSize, total);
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
    private Pagination<UserThread> findByTagsIdsPaginatedSorted(final List<Long> tags, final int pageNum,
            final int pageSize, Orders order) {
        if (tags.isEmpty()) {
            throw new IllegalArgumentException("Empty tags list");
        }

        // PAIN
        final String tags_rows = String.join(",",
                new ArrayList<>(Collections.nCopies(tags.size(), "(CAST(? AS BIGINT))")));

        final String sql = String
                .format("""
                        SELECT t.*,
                            u.email,
                            u.image_id,
                            (tc.thread_id IS NOT NULL) AS is_closed,
                            (th.thread_id IS NOT NULL) AS is_hidden,
                            COUNT(DISTINCT a.id) AS answer_count,
                            ARRAY_AGG(DISTINCT t2.id || ':' || t2.tag) FILTER (WHERE t2.tag IS NOT NULL) AS tags,
                            ARRAY_AGG(DISTINCT ta.image_id) FILTER (WHERE ta.image_id IS NOT NULL) AS attachments
                        FROM threads t
                            JOIN users u ON t.user_id = u.id
                            LEFT JOIN thread_closed tc ON t.id = tc.thread_id
                            LEFT JOIN thread_hidden th ON t.id = th.thread_id
                            LEFT JOIN answers a ON t.id = a.thread_id
                            LEFT JOIN thread_tags tt ON t.id = tt.thread_id
                            LEFT JOIN tags t2 ON tt.tag_id = t2.id
                            LEFT JOIN thread_attachments ta ON t.id = ta.thread_id
                        GROUP BY t.id,
                            u.id,
                            tc.thread_id,
                            th.thread_id,
                            u.image_id
                        HAVING th.thread_id IS NULL
                            AND ARRAY_AGG(DISTINCT tt.tag_id) && ARRAY [%s]
                        %s, t.created_at DESC
                        LIMIT ? OFFSET ?;
                        """, tags_rows, order);

        List<Long> args = new ArrayList<>(tags);
        args.add(Integer.valueOf(pageSize).longValue());
        args.add(Integer.valueOf((pageNum - 1) * pageSize).longValue());

        final List<UserThread> uts = jdbcTemplate.query(sql, ROW_MAPPER, args.toArray())
                .stream()
                .toList();

        final String countSql = String
                .format("""
                        SELECT COUNT(*)
                        FROM (
                                SELECT DISTINCT t.id
                                FROM threads t
                                    JOIN thread_tags tt ON t.id = tt.thread_id
                                WHERE t.id NOT IN (SELECT thread_id FROM thread_hidden)
                                GROUP BY t.id
                                HAVING ARRAY_AGG(DISTINCT tt.tag_id) && ARRAY [%s]
                            ) AS use_less;
                        """, tags_rows);

        final long total = Objects.requireNonNull(jdbcTemplate.queryForObject(countSql, Long.class, tags.toArray()));

        return new Pagination<>(uts, pageNum, pageSize, total);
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
    public List<UserThread> searchByText(final String queryText, final boolean requireAllTerms) {
        String processedQueryStr = queryText.toLowerCase().toLowerCase().trim()
                .replaceAll("[^a-zA-Z0-9\\s]", "");

        if (!requireAllTerms) {
            processedQueryStr = processedQueryStr
                    .replaceAll("\\s+", ":* | ") + ":*";
        } else {
            processedQueryStr = processedQueryStr
                    .replaceAll("\\s+", ":* & ") + ":*";
        }

        return jdbcTemplate
                .query("""
                        SELECT t.*,
                            u.email,
                            u.image_id,
                            (tc.thread_id IS NOT NULL) AS is_closed,
                            (th.thread_id IS NOT NULL) AS is_hidden,
                            COUNT(DISTINCT a.id) AS answer_count,
                            ARRAY_AGG(DISTINCT t2.id || ':' || t2.tag) FILTER (WHERE t2.tag IS NOT NULL) AS tags,
                            ARRAY_AGG(DISTINCT ta.image_id) FILTER (WHERE ta.image_id IS NOT NULL) AS attachments,
                            ts_rank_cd(
                                to_tsvector('english', t.title || ' ' || t.body),
                                to_tsquery('english', ?)
                            ) AS rank
                        FROM threads t
                            JOIN users u ON t.user_id = u.id
                            LEFT JOIN thread_closed tc ON t.id = tc.thread_id
                            LEFT JOIN thread_hidden th ON t.id = th.thread_id
                            LEFT JOIN answers a ON t.id = a.thread_id
                            LEFT JOIN thread_tags tt ON t.id = tt.thread_id
                            LEFT JOIN tags t2 ON tt.tag_id = t2.id
                            LEFT JOIN thread_attachments ta ON t.id = ta.thread_id
                        WHERE to_tsquery('english', ?) @@ to_tsvector('english', t.title || ' ' || t.body) AND th.thread_id IS NULL
                        GROUP BY tc.thread_id,
                            t.id,
                            u.email,
                            th.thread_id,
                            u.image_id
                        ORDER BY rank DESC
                        LIMIT 10;
                        """,
                        ROW_MAPPER,
                        processedQueryStr, processedQueryStr)
                .stream()
                .toList();
    }

    @Override
    public UserThreadReport reportUserThread(final UserWithoutRoles user, final UserThread reportedThread,
            final String reportReason) {
        final long status_id = Objects.requireNonNull(jdbcTemplate
                .queryForObject("SELECT id FROM report_status WHERE status LIKE ?", long.class,
                        ReportStatus.OPEN.toString()));

        Map<String, Object> data = Map.of("user_id", user.getId(), "thread_id", reportedThread.getId(), "reported_id",
                reportedThread.getUser().getId(), "report_reason", reportReason, "report_status", status_id);

        long id;
        try {
            id = ((Number) Objects.requireNonNull(reportsJdbcInsert.executeAndReturnKeyHolder(data).getKeys())
                    .get("id"))
                    .longValue();
        } catch (DataIntegrityViolationException e) {
            throw new InvalidEntryException("Thread, User, or reported User doesn't exist", e);
        }

        Timestamp createdAt = new Timestamp(System.currentTimeMillis());

        return new UserThreadReport(id, user, reportedThread, reportReason, createdAt, ReportStatus.OPEN);
    }

    @Override
    @Deprecated(forRemoval = true)
    public Pagination<UserThreadReport> getThreadReportsPaginated(final int pageNum, final int pageSize) {
        List<UserThreadReport> reports = jdbcTemplate.query("SELECT tr.id, " +
                "u.id, " +
                "u.email, " +
                "u.image_id," +
                "t.id, " +
                "ru.id, " +
                "ru.email, " +
                "t.title, " +
                "t.body, " +
                "t.created_at, " +
                "t.correct, " +
                "tr.report_reason, " +
                "tr.created_at, " +
                "rs.status, " +
                "(tc.thread_id IS NOT NULL) AS is_closed, " +
                "(th.thread_id IS NOT NULL) AS is_hidden, " +
                "COUNT(DISTINCT a.id) AS answer_count, " +
                "ARRAY_AGG(DISTINCT t2.id || ':' || t2.tag) FILTER (WHERE t2.tag IS NOT NULL) AS tags, " +
                "ARRAY_AGG(DISTINCT ta.image_id) FILTER (WHERE ta.image_id IS NOT NULL) AS attachments " +
                "FROM thread_reports tr " +
                "JOIN report_status rs ON tr.report_status = rs.id " +
                "JOIN users u ON tr.user_id = u.id " +
                "JOIN threads t ON tr.thread_id = t.id " +
                "JOIN users ru ON t.user_id = ru.id " +
                "LEFT JOIN thread_closed tc ON t.id = tc.thread_id " +
                "LEFT JOIN thread_hidden th ON t.id = th.thread_id " +
                "LEFT JOIN answers a ON t.id = a.thread_id " +
                "LEFT JOIN thread_tags tt ON t.id = tt.thread_id " +
                "LEFT JOIN tags t2 ON tt.tag_id = t2.id " +
                "LEFT JOIN thread_attachments ta ON t.id = ta.thread_id " +
                "GROUP BY tr.id," +
                "u.id, " +
                "tc.thread_id, " +
                "rs.id, " +
                "a.id, " +
                "ru.id, " +
                "ta.thread_id, " +
                "ta.image_id, " +
                "t.id, " +
                "tt.thread_id, " +
                "tt.tag_id, " +
                "t2.id, " +
                "th.thread_id, " +
                "u.image_id " +
                "ORDER BY t.created_at DESC " +
                "LIMIT ? OFFSET ? ",
                REPORT_ROW_MAPPER,
                pageSize, (pageNum - 1) * pageSize).stream().toList();

        final long total = Objects
                .requireNonNull(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM thread_reports", Long.class));

        return new Pagination<>(reports, pageNum, pageSize, total);
    }

    /**
     * Retrieves a page of thread reports in the DB.
     *
     * @param pageNum  The page number to retrieve (1-indexed).
     * @param pageSize The number of reports per page.
     * @param filter   The filter to be applied when querying.
     * @return A list of paginated thread reports.
     */
    private Pagination<UserThreadReport> getThreadReportsPaginated(final int pageNum, final int pageSize,
            Filters filter) {
        final String query = String
                .format("""
                        SELECT DISTINCT tr.id AS tr_id,
                            tr.report_reason AS tr_report_reason,
                            tr.created_at AS tr_created_at,
                            rs.status AS rs_status,
                            u.id AS u_id,
                            u.email AS u_email,
                            u.image_id AS u_image_id,
                            t.id AS t_id,
                            t.title AS t_title,
                            t.body AS t_body,
                            t.created_at AS t_created_at,
                            t.correct AS t_correct,
                            ru.id AS ru_id,
                            ru.email AS ru_email,
                            ru.image_id AS ru_image_id,
                            (tc.thread_id IS NOT NULL) AS is_closed,
                            (th.thread_id IS NOT NULL) AS is_hidden,
                            COUNT(DISTINCT a.id) AS answer_count,
                            ARRAY_AGG(DISTINCT t2.id || ':' || t2.tag) FILTER (WHERE t2.tag IS NOT NULL) AS tags,
                            ARRAY_AGG(DISTINCT ta.image_id) FILTER (WHERE ta.image_id IS NOT NULL) AS attachments
                        FROM thread_reports tr
                            JOIN report_status rs ON tr.report_status = rs.id
                            JOIN users u ON tr.user_id = u.id
                            JOIN threads t ON tr.thread_id = t.id
                            JOIN users ru ON t.user_id = ru.id
                            LEFT JOIN thread_closed tc ON t.id = tc.thread_id
                            LEFT JOIN thread_hidden th ON t.id = th.thread_id
                            LEFT JOIN answers a ON t.id = a.thread_id
                            LEFT JOIN thread_tags tt ON t.id = tt.thread_id
                            LEFT JOIN tags t2 ON tt.tag_id = t2.id
                            LEFT JOIN thread_attachments ta ON t.id = ta.thread_id
                        %s
                        GROUP BY tr.id,
                            rs.id,
                            u.id,
                            t.id,
                            ru.id,
                            a.id,
                            tc.thread_id,
                            ta.thread_id,
                            ta.image_id,
                            tt.thread_id,
                            th.thread_id,
                            u.image_id
                        ORDER BY t.created_at DESC
                        LIMIT ? OFFSET ?;
                        """,
                        filter.getQueryFor(UserThread.class));

        List<UserThreadReport> reports = jdbcTemplate.query(query,
                REPORT_ROW_MAPPER,
                pageSize, (pageNum - 1) * pageSize).stream().toList();

        final String totalQuery = String
                .format("""
                        SELECT COUNT(*)
                        FROM thread_reports tr
                            JOIN report_status rs ON tr.report_status = rs.id
                            JOIN threads t ON t.id = tr.thread_id
                            LEFT JOIN thread_hidden th ON t.id = th.thread_id
                        %s
                        """, filter.getQueryFor(UserThread.class));

        final long total = Objects.requireNonNull(jdbcTemplate.queryForObject(totalQuery, Long.class));

        return new Pagination<>(reports, pageNum, pageSize, total);
    }

    @Override
    public Pagination<UserThreadReport> getOpenThreadReportsPaginated(final int pageNum, final int pageSize) {
        return getThreadReportsPaginated(pageNum, pageSize, Filters.Open);
    }

    @Override
    public Pagination<UserThreadReport> getApprovedThreadReportsPaginated(final int pageNum, final int pageSize) {
        return getThreadReportsPaginated(pageNum, pageSize, Filters.Approved);
    }

    @Override
    public Pagination<UserThreadReport> getRejectedThreadReportsPaginated(final int pageNum, final int pageSize) {
        return getThreadReportsPaginated(pageNum, pageSize, Filters.Rejected);
    }

    @Override
    public Pagination<UserThreadReport> getAllThreadReportsPaginated(final int pageNum, final int pageSize) {
        return getThreadReportsPaginated(pageNum, pageSize, Filters.All);
    }

    @Override
    public Optional<UserThreadReport> getThreadReportById(final long reportId) {
        return jdbcTemplate.query("SELECT tr.id AS tr_id, " +
                "u.id AS u_id, " +
                "u.email AS u_email, " +
                "u.image_id AS u_image_id, " +
                "t.id AS t_id, " +
                "ru.id AS ru_id, " +
                "ru.email AS ru_email, " +
                "ru.image_id AS ru_image_id, " +
                "t.title AS t_title, " +
                "t.body AS t_body, " +
                "t.created_at AS t_created_at, " +
                "t.correct AS t_correct, " +
                "tr.report_reason AS tr_report_reason, " +
                "tr.created_at AS tr_created_at, " +
                "rs.status AS rs_status, " +
                "(tc.thread_id IS NOT NULL) AS is_closed, " +
                "(th.thread_id IS NOT NULL) AS is_hidden, " +
                "COUNT(DISTINCT a.id) AS answer_count, " +
                "ARRAY_AGG(DISTINCT t2.id || ':' || t2.tag) FILTER (WHERE t2.tag IS NOT NULL) AS tags, " +
                "ARRAY_AGG(DISTINCT ta.image_id) FILTER (WHERE ta.image_id IS NOT NULL) AS attachments " +
                "FROM thread_reports tr " +
                "JOIN report_status rs ON tr.report_status = rs.id " +
                "JOIN users u ON tr.user_id = u.id " +
                "JOIN threads t ON tr.thread_id = t.id " +
                "JOIN users ru ON t.user_id = ru.id " +
                "LEFT JOIN thread_closed tc ON t.id = tc.thread_id " +
                "LEFT JOIN thread_hidden th ON t.id = th.thread_id " +
                "LEFT JOIN answers a ON t.id = a.thread_id " +
                "LEFT JOIN thread_tags tt ON t.id = tt.thread_id " +
                "LEFT JOIN tags t2 ON tt.tag_id = t2.id " +
                "LEFT JOIN thread_attachments ta ON t.id = ta.thread_id " +
                "WHERE tr.id = ? " +
                "GROUP BY tr.id," +
                "u.id, " +
                "tc.thread_id, " +
                "rs.id, " +
                "a.id, " +
                "ru.id, " +
                "ta.thread_id, " +
                "ta.image_id, " +
                "t.id, " +
                "tt.thread_id, " +
                "u.image_id, " +
                "tt.tag_id, " +
                "t2.id," +
                "th.thread_id " +
                "ORDER BY t.created_at DESC", REPORT_ROW_MAPPER, reportId).stream().findFirst();
    }

    @Override
    public Pagination<UserThreadReport> getThreadReportsToUserIdPaginated(final long userId, final int pageNum,
            final int pageSize) {
        List<UserThreadReport> reports = jdbcTemplate.query("SELECT tr.id AS tr_id, " +
                "u.id AS u_id, " +
                "u.email AS u_email, " +
                "u.image_id AS u_image_id, " +
                "t.id AS t_id, " +
                "ru.id AS ru_id, " +
                "ru.email AS ru_email, " +
                "ru.image_id AS ru_image_id, " +
                "t.title AS t_title, " +
                "t.body AS t_body, " +
                "t.created_at AS t_created_at, " +
                "t.correct AS t_correct, " +
                "tr.report_reason AS tr_report_reason, " +
                "tr.created_at AS tr_created_at, " +
                "rs.status AS rs_status, " +
                "(tc.thread_id IS NOT NULL) AS is_closed, " +
                "(th.thread_id IS NOT NULL) AS is_hidden, " +
                "COUNT(DISTINCT a.id) AS answer_count, " +
                "ARRAY_AGG(DISTINCT t2.id || ':' || t2.tag) FILTER (WHERE t2.tag IS NOT NULL) AS tags, " +
                "ARRAY_AGG(DISTINCT ta.image_id) FILTER (WHERE ta.image_id IS NOT NULL) AS attachments " +
                "FROM thread_reports tr " +
                "JOIN report_status rs ON tr.report_status = rs.id " +
                "JOIN users u ON tr.user_id = u.id " +
                "JOIN threads t ON tr.thread_id = t.id " +
                "JOIN users ru ON t.user_id = ru.id " +
                "LEFT JOIN thread_closed tc ON t.id = tc.thread_id " +
                "LEFT JOIN thread_hidden th ON t.id = th.thread_id " +
                "LEFT JOIN answers a ON t.id = a.thread_id " +
                "LEFT JOIN thread_tags tt ON t.id = tt.thread_id " +
                "LEFT JOIN tags t2 ON tt.tag_id = t2.id " +
                "LEFT JOIN thread_attachments ta ON t.id = ta.thread_id " +
                "WHERE ru.id = ? " +
                "GROUP BY tr.id," +
                "u.id, " +
                "tc.thread_id, " +
                "rs.id, " +
                "a.id, " +
                "ru.id, " +
                "ta.thread_id, " +
                "ta.image_id, " +
                "u.image_id, " +
                "t.id, " +
                "tt.thread_id, " +
                "tt.tag_id, " +
                "t2.id, " +
                "th.thread_id " +
                "ORDER BY t.created_at DESC " +
                "LIMIT ? OFFSET ?",
                REPORT_ROW_MAPPER,
                userId, pageSize, (pageNum - 1) * pageSize).stream().toList();

        final long total = Objects
                .requireNonNull(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM thread_reports tr " +
                        "JOIN threads t ON tr.thread_id = t.id " +
                        "WHERE t.user_id = ?", Long.class, userId));

        return new Pagination<>(reports, pageNum, pageSize, total);
    }

    @Override
    public void markCorrect(UserThread thread, UserAnswer answer) {
        jdbcTemplate.update("UPDATE threads SET correct = ? WHERE id = ?", answer.getId(), thread.getId());
    }

    @Override
    public void deleteByThreadId(final long threadId) {
        jdbcTemplate.update("UPDATE threads SET correct = NULL WHERE id = ?", threadId);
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

    @Override
    public void openThreadById(final long threadId) {
        jdbcTemplate.update("DELETE FROM thread_closed WHERE thread_id = ?", threadId);
    }

    @Override
    public void hideThreadById(final long threadId) {
        try {
            hiddenJdbcInsert.execute(Map.of("thread_id", threadId));
        } catch (DataIntegrityViolationException e) {
            throw new InvalidEntryException("Thread is already hidden!", e);
        }
    }

    @Override
    public void unhideThreadById(final long threadId) {
        jdbcTemplate.update("DELETE FROM thread_hidden WHERE thread_id = ?", threadId);
    }

    @Override
    public void setReportStatus(UserThreadReport userAnswerReport, ReportStatus status) {
        final long status_id = Objects.requireNonNull(jdbcTemplate
                .queryForObject("SELECT id FROM report_status WHERE status LIKE ?", long.class, status.toString()));

        jdbcTemplate.update("UPDATE thread_reports SET report_status = ? WHERE id = ?", status_id,
                userAnswerReport.getId());
    }

    @Override
    public Optional<UserThread> getRandomThread() {
        return jdbcTemplate
                .query("""
                        WITH potential_threads AS (
                            SELECT t.*,
                                u.email,
                                u.image_id,
                                (tc.thread_id IS NOT NULL) AS is_closed,
                                (th.thread_id IS NOT NULL) AS is_hidden,
                                COUNT(DISTINCT a.id) AS answer_count,
                                ARRAY_AGG(DISTINCT t2.id || ':' || t2.tag) FILTER (WHERE t2.tag IS NOT NULL) AS tags,
                                ARRAY_AGG(DISTINCT ta.image_id) FILTER (WHERE ta.image_id IS NOT NULL) AS attachments
                            FROM threads t
                                JOIN users u ON t.user_id = u.id
                                LEFT JOIN thread_closed tc ON t.id = tc.thread_id
                                LEFT JOIN thread_hidden th ON t.id = th.thread_id
                                LEFT JOIN answers a ON t.id = a.thread_id
                                LEFT JOIN thread_tags tt ON t.id = tt.thread_id
                                LEFT JOIN tags t2 ON tt.tag_id = t2.id
                                LEFT JOIN thread_attachments ta ON t.id = ta.thread_id
                            WHERE th.thread_id IS NULL
                                AND t.correct IS NULL
                                AND t.created_at >= NOW() - INTERVAL '7 day'
                            GROUP BY t.id,
                                u.id,
                                tc.thread_id,
                                th.thread_id
                            HAVING COUNT(DISTINCT a.id) <= 3
                        )
                        SELECT *
                        FROM potential_threads
                        LIMIT 1 OFFSET (
                                SELECT COUNT(*) * RANDOM()
                                FROM potential_threads
                            );
                        """, ROW_MAPPER).stream().findFirst();
    };

    private enum Orders {
        CreatedAtAsc(asc("t.created_at")),
        CreatedAtDesc(desc("t.created_at")),
        AnswerCountAsc(asc("answer_count")),
        AnswerCountDesc(desc("answer_count"));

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

    public enum Filters {
        All(),
        Open(ReportStatus.OPEN, false),
        Approved(ReportStatus.APPROVED),
        Rejected(ReportStatus.REJECTED);

        final String query;
        final boolean includeHidden;

        Filters(final ReportStatus status, final boolean includeHidden) {
            this.query = query(status.toString());
            this.includeHidden = includeHidden;
        }

        Filters(final ReportStatus status) {
            this(status, true);
        }

        Filters() {
            this.query = "";
            this.includeHidden = true;
        }

        private static String query(final String status) {
            return String.format("WHERE rs.status = '%s'", status);
        }

        public String getQueryFor(Class<?> containerClass) {
            return includeHidden ? query
                    : String.format("%s AND %s", query,
                            containerClass.equals(UserThread.class) ? "th.thread_id IS NULL" : "ah.answer_id IS NULL");
        }

        @Override
        public String toString() {
            return query;
        }
    }
}
