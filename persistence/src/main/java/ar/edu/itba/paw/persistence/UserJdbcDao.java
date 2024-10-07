package ar.edu.itba.paw.persistence;

import java.sql.Array;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import javax.sql.DataSource;

import ar.edu.itba.paw.models.Pagination;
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

    private static final RowMapper<User> ROW_MAPPER = (rs, rowNum) -> {
        final Array rolesArray = rs.getArray("roles");
        final List<Roles> roles = Objects.isNull(rolesArray)
                ? List.of()
                // Please, don't ask
                : Arrays.stream((Object[]) rolesArray.getArray()).map(o -> Roles.valueOf((String) o)).toList();

        return new User(rs.getLong("id"),
                rs.getString("email"), roles, rs.getLong("image_id"));
    };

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
        return jdbcTemplate
                .query("""
                        SELECT u.id,
                            u.email,
                            u.image_id,
                            ARRAY_AGG(r.role) FILTER (WHERE r.role IS NOT NULL) AS roles
                        FROM users u
                            LEFT JOIN user_roles ur ON u.id = ur.user_id
                            LEFT JOIN roles r ON ur.role_id = r.id
                        WHERE u.id = ?
                        GROUP BY u.id;
                        """,
                        ROW_MAPPER, id)
                .stream().findFirst();
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return jdbcTemplate
                .query("""
                        SELECT u.id,
                            u.email,
                            u.image_id,
                            ARRAY_AGG(r.role) FILTER (WHERE r.role IS NOT NULL) AS roles
                        FROM users u
                            LEFT JOIN user_roles ur ON u.id = ur.user_id
                            LEFT JOIN roles r ON ur.role_id = r.id
                        WHERE u.email = ?
                        GROUP BY u.id;
                        """, ROW_MAPPER, email)
                .stream().findFirst();
    }

    @Override
    public List<User> searchUsersByText(final String query) {
        String processedQueryStr = query.toLowerCase().trim()
                .replaceAll("[^a-zA-Z0-9.\\s]", "").replaceAll("\\s+", ":* | ") + ":*";

        return jdbcTemplate.query("""
                SELECT u.id,
                       u.email,
                       u.image_id,
                       ARRAY_AGG(r.role) FILTER (WHERE r.role IS NOT NULL) AS roles,
                       ts_rank_cd(
                            to_tsvector('english', u.email),
                            to_tsquery('english', ?)
                       ) AS rank
                FROM users u
                    LEFT JOIN user_roles ur ON u.id = ur.user_id
                    LEFT JOIN roles r ON ur.role_id = r.id
                WHERE to_tsquery('english', ?) @@ to_tsvector('english', u.email)
                GROUP BY u.id
                ORDER BY rank DESC, u.email
                LIMIT 15;
                """, ROW_MAPPER, processedQueryStr, processedQueryStr);
    }

    @Override
    public Pagination<User> getAllUsersPaginated(final long pageNum, final long pageSize) {
        List<User> users = jdbcTemplate.query("""
                SELECT u.id,
                u.email,
                u.image_id,
                ARRAY_AGG(r.role) FILTER (WHERE r.role IS NOT NULL) AS roles
                FROM users u
                    LEFT JOIN user_roles ur ON u.id = ur.user_id
                    LEFT JOIN roles r ON ur.role_id = r.id
                GROUP BY u.id
                ORDER BY u.email
                LIMIT ? OFFSET ?;
                """, ROW_MAPPER, pageSize, (pageNum - 1) * pageSize).stream().toList();

        final long total = Objects
                .requireNonNull(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM users", Long.class));

        return new Pagination<>(users, pageNum, pageSize, total);
    }

    @Override
    public Pagination<User> getAllBlockedUsersPaginated(final long pageNum, final long pageSize) {
        List<User> users = jdbcTemplate.query("""
                SELECT u.id,
                    u.email,
                    u.image_id,
                    ARRAY_AGG(r.role) FILTER (WHERE r.role IS NOT NULL) AS roles
                FROM users u
                LEFT JOIN user_roles ur ON u.id = ur.user_id
                LEFT JOIN roles r ON ur.role_id = r.id
                WHERE r.role LIKE 'BLOCKED'
                GROUP BY u.id
                LIMIT ? OFFSET ?;
                """, ROW_MAPPER, pageSize, (pageNum - 1) * pageSize).stream().toList();

        final long total = Objects.requireNonNull(jdbcTemplate.queryForObject("SELECT COUNT(*) " +
                "FROM user_roles ur " +
                "JOIN roles r ON ur.role_id = r.id AND r.role LIKE 'BLOCKED'", Long.class));

        return new Pagination<>(users, pageNum, pageSize, total);
    }

    @Override
    public Optional<String> getPasswordHash(long id) {
        return jdbcTemplate.query("SELECT password FROM users WHERE id = ?",
                (rs, rowNum) -> rs.getString("password"), id)
                .stream().findFirst();
    }

    @Override
    public void setUserRole(long id, Roles role) {
        final Long role_id = jdbcTemplate.query("SELECT id FROM roles WHERE role LIKE ?",
                (rs, rowNum) -> rs.getLong("id"), role.toString()).stream().findFirst().orElse(null);

        if (role_id != null) {
            Map<String, Object> data = Map.of("user_id", id, "role_id", role_id);
            jdbcInsertRoles.execute(data);
        } else {
            throw new InvalidEntryException("Intended Role does not exist", null);
        }
    }

    @Override
    public void removeUserRole(long id, Roles role) {
        final Long role_id = jdbcTemplate.query("SELECT id FROM roles WHERE role LIKE ?",
                (rs, rowNum) -> rs.getLong("id"), role.toString()).stream().findFirst().orElse(null);

        if (role_id != null) {
            jdbcTemplate.update("DELETE FROM user_roles WHERE role_id = ? AND user_id = ?", role_id, id);
        } else {
            throw new InvalidEntryException("Intended Role does not exist", null);
        }
    }

    @Override
    public void setUserPicture(long userId, long imageId) {
        try {
            jdbcTemplate.update("UPDATE users SET image_id = ? WHERE id = ?", imageId, userId);
        } catch (DataIntegrityViolationException e) {
            throw new InvalidEntryException("Image does not exist", e);
        }
    }
}
