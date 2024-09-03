package ar.edu.itba.paw.persistence;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.sql.DataSource;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;

@Repository
public class UserJdbcDao implements UserDao {
    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert jdbcInsert;

    private static final RowMapper<User> ROW_MAPPER = (rs, rowNum) -> new User(rs.getLong("id"),
            rs.getString("email"));

    public UserJdbcDao(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        jdbcInsert = new SimpleJdbcInsert(ds).withTableName("users").usingGeneratedKeyColumns("id");
    }

    @Override
    public User create(String email, String password) {
        Map<String, String> data = Map.of("email", email, "password", password);

        try {
            Number id = jdbcInsert.executeAndReturnKey(data);
            return new User(id.longValue(), email);
        } catch (DataIntegrityViolationException e) {
            throw new InvalidEntryException("User with that email already exists", e);
        }
    }

    @Override
    public Optional<User> findById(long id) {
        return jdbcTemplate.query("SELECT id, email FROM users WHERE id = ?", ROW_MAPPER, id).stream().findFirst();
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return jdbcTemplate.query("SELECT id, email FROM users WHERE email = ?", ROW_MAPPER, email).stream()
                .findFirst();
    }

    @Override
    public Optional<String> getPasswordHash(long id) {
        return jdbcTemplate.query("SELECT password FROM users WHERE id = ?",
                (rs, rowNum) -> rs.getString("password"), id)
                .stream().findFirst();
    }
}
