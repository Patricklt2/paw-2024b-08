package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.UserAnswer;
import ar.edu.itba.paw.models.UserThread;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.InvalidDataAccessApiUsageException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class UserAnswerJdbcDao implements UserAnswerDao {
    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert jdbcInsert;

    private static final RowMapper<UserAnswer> ROW_MAPPER = (rs, rowNum) -> new UserAnswer(
            rs.getLong("id"),
            rs.getLong("user_id"),
            rs.getString("thread_id"),
            rs.getString("body"),
            rs.getTimestamp("created_at"));

    public UserAnswerJdbcDao(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        jdbcInsert = new SimpleJdbcInsert(ds).withTableName("answers").usingGeneratedKeyColumns("id");
    }

    @Override
    public UserAnswer create(final User user, final UserThread thread, final String answer){
        Map<String, Object> data = Map.of("user_id", user.getId(), "thread_id", thread.getId(), "body", answer);

        Map<String, Object> keys;

        try {
            keys = jdbcInsert.executeAndReturnKeyHolder(data).getKeys();
        } catch(DataIntegrityViolationException e){
            throw new InvalidDataAccessApiUsageException("Answer with that UserId already exists", e);
        }

        if(keys == null || !keys.containsKey("id") || !keys.containsKey("created_at")){
            throw new IllegalArgumentException("Generated keys missing");
        }

        long id = ((Number) keys.get("id")).longValue();
        Timestamp createdAt = (Timestamp) keys.get("created_at");

        return new UserAnswer(id, user.getId(), thread.getId().toString(), answer, createdAt);
    }

    @Override
    public Optional<UserAnswer> findById(final long id) {
        return jdbcTemplate.query("SELECT id, user_id, thread_id, body, created_at FROM answers WHERE id = ?", ROW_MAPPER, id).stream().findFirst();
    }

    @Override
    public List<UserAnswer> findByThreadId(final long id) {
        return jdbcTemplate.query("SELECT id, user_id, thread_id, body, created_at FROM answers WHERE thread_id = ?", ROW_MAPPER, id);
    }
}
