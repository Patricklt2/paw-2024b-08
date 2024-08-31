package ar.edu.itba.paw.persistence;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.sql.DataSource;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import ar.edu.itba.paw.models.Tag;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.UserAnswer;
import ar.edu.itba.paw.models.UserThread;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;

@Repository
public class UserThreadJdbcDao implements UserThreadDao {
    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert jdbcInsert;

    private final SimpleJdbcInsert tagsJdbcInsert;

    private final SimpleJdbcInsert attachmentsJdbcInsert;

    private static final RowMapper<UserThread> ROW_MAPPER = (rs, rowNum) -> new UserThread(
            rs.getLong("id"),
            rs.getLong("user_id"),
            rs.getString("title"),
            rs.getString("body"),
            rs.getTimestamp("created_at"),
            rs.getLong("correct"));

    public UserThreadJdbcDao(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        jdbcInsert = new SimpleJdbcInsert(ds).withTableName("threads").usingGeneratedKeyColumns("id", "created_at");

        tagsJdbcInsert = new SimpleJdbcInsert(ds).withTableName("thread_tags");

        attachmentsJdbcInsert = new SimpleJdbcInsert(ds).withTableName("thread_attachments");
    }

    @Override
    @Transactional
    public UserThread create(User user, String title, String body, List<Tag> tags, List<byte[]> attachments) {
        Map<String, Object> data = Map.of("user_id", user.getId(), "title", title, "body", body);

        Map<String, Object> keys;
        try {
            keys = jdbcInsert.executeAndReturnKeyHolder(data).getKeys();
        } catch (DataIntegrityViolationException e) {
            // I _think_ that's the only possible reason for a
            // DataIntegrityViolationException here
            throw new InvalidEntryException("User doesn't exists", e);
        }

        if (keys == null || !keys.containsKey("id") || !keys.containsKey("created_at")) {
            throw new IllegalStateException("Generated keys not found");
        }

        long id = ((Number) keys.get("id")).longValue();
        Timestamp createdAt = (Timestamp) keys.get("created_at");

        try {
            tags.forEach(e -> {
                Map<String, Object> tagData = Map.of("thread_id", id, "tag_id", e.getId());
                tagsJdbcInsert.execute(tagData);
            });
        } catch (DataIntegrityViolationException e) {
            throw new InvalidEntryException("Unexpected error creating ", e);
        }

        try {
            tags.forEach(e -> {
                Map<String, Object> tagData = Map.of("thread_id", id, "tag_id", e.getId());
                tagsJdbcInsert.execute(tagData);
            });
        } catch (DataIntegrityViolationException e) {
            throw new InvalidEntryException("Unexpected error creating ", e);
        }

        UserThread ut = new UserThread(id, user.getId(), title, body, createdAt, null);
        ut.setTags(tags);
        return ut;
    }

    @Override
    public Optional<UserThread> findById(long id) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void markCorrect(UserThread thread, UserAnswer answer) {
        // TODO Auto-generated method stub

    }
}
