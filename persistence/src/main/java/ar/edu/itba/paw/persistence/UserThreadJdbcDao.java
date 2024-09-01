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

import ar.edu.itba.paw.models.Image;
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
        jdbcInsert = new SimpleJdbcInsert(ds).withTableName("threads").usingGeneratedKeyColumns("id");

        tagsJdbcInsert = new SimpleJdbcInsert(ds).withTableName("thread_tags");

        attachmentsJdbcInsert = new SimpleJdbcInsert(ds).withTableName("thread_attachments");
    }

    @Override
    public UserThread create(User user, String title, String body, List<Tag> tags, List<Image> attachments) {
        Map<String, Object> data = Map.of("user_id", user.getId(), "title", title, "body", body);

        long id;
        try {
            id = jdbcInsert.executeAndReturnKey(data).longValue();
        } catch (DataIntegrityViolationException e) {
            // I _think_ that's the only possible reason for a
            // DataIntegrityViolationException here
            throw new InvalidEntryException("User doesn't exists", e);
        }

        Timestamp createdAt = new Timestamp(System.currentTimeMillis());

        try {
            tags.forEach(tag -> {
                Map<String, Long> tagData = Map.of("thread_id", id, "tag_id", tag.getId());
                tagsJdbcInsert.execute(tagData);
            });
        } catch (DataIntegrityViolationException e) {
            throw new InvalidEntryException("Unexpected error adding tags", e);
        }

        try {
            attachments.forEach(attch -> {
                Map<String, Long> imageData = Map.of("thread_id", id, "image_id", attch.getId());
                attachmentsJdbcInsert.execute(imageData);
            });
        } catch (DataIntegrityViolationException e) {
            throw new InvalidEntryException("Unexpected error adding attachments", e);
        }

        UserThread ut = new UserThread(id, user.getId(), title, body, createdAt, null);
        ut.setTags(tags);
        ut.setAttachments(attachments.stream().map(Image::getId).toList());

        return ut;
    }

    @Override
    public Optional<UserThread> findById(long id) {
        return jdbcTemplate.query("SELECT * FROM threads WHERE id = ?", ROW_MAPPER, id).stream().findFirst();
    }

    @Override
    public List<UserThread> findByUserId(long id) {
        return jdbcTemplate.query("SELECT * FROM threads WHERE user_id = ?", ROW_MAPPER, id);
    }

    @Override
    public void markCorrect(UserThread thread, UserAnswer answer) {
        jdbcTemplate.update("UPDATE threads SET correct = ? WHERE id = ?", answer.getId(), thread.getId());
    }
}
