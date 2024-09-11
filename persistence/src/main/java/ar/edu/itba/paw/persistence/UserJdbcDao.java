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

import ar.edu.itba.paw.models.Roles;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;

@Repository
public class UserJdbcDao implements UserDao {
    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert jdbcInsert;
    private final SimpleJdbcInsert jdbcInsertRoles;

    private static final RowMapper<User> ROW_MAPPER = (rs, rowNum) -> new User(rs.getLong("id"),
            rs.getString("email"));

    public UserJdbcDao(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        jdbcInsert = new SimpleJdbcInsert(ds).withTableName("users").usingGeneratedKeyColumns("id");
        jdbcInsertRoles = new SimpleJdbcInsert(ds).withTableName("user_roles");
    }

    @Override
    public User create(String email, String password) {
        Map<String, String> data = Map.of("email", email, "password", password);

        long id;
        try {
            id = jdbcInsert.executeAndReturnKey(data).longValue();
        } catch (DataIntegrityViolationException e) {
            throw new InvalidEntryException("User with that email already exists", e);
        }

        User user = new User(id, email);
        user.setRoles(List.of());

        return user;
    }

    @Override
    public Optional<User> findById(long id) {
        return jdbcTemplate.query("SELECT id, email FROM users WHERE id = ?", ROW_MAPPER, id)
                .stream().map(this::searchAttributes).findFirst();
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return jdbcTemplate.query("SELECT id, email FROM users WHERE email = ?", ROW_MAPPER, email)
                .stream().map(this::searchAttributes).findFirst();
    }

    @Override
    public Optional<String> getPasswordHash(long id) {
        return jdbcTemplate.query("SELECT password FROM users WHERE id = ?",
                (rs, rowNum) -> rs.getString("password"), id)
                .stream().findFirst();
    }

    @Override
    public void setUserRole(long id, Roles role) {
        final Long role_id = jdbcTemplate.query("SELECT id FROM roles WHERE LOWER(role) = ?",
                (rs, rowNum) -> rs.getLong("id"), role.toString().toLowerCase()).stream().findFirst().orElse(null);

        if (role_id != null) {
            Map<String, Object> data = Map.of("user_id", id, "role_id", role_id);
            jdbcInsertRoles.execute(data);
        } else {
            throw new InvalidEntryException("Intended Role does not exist", null);
        }
    }

    private User searchAttributes(User u) {
        List<Roles> roles = jdbcTemplate.query(
                "SELECT role FROM user_roles JOIN roles ON user_roles.role_id = roles.id WHERE user_id = ?",
                (rs, rowNum) -> Roles.valueOf(rs.getString("role")), u.getId());
        u.setRoles(roles);

        return u;
    }
}
