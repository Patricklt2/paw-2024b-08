package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.Tag;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

@Repository
public class TagJdbcDao implements TagDao {
    private final JdbcTemplate jdbcTemplate;

    private static final RowMapper<Tag> ROW_MAPPER = (rs, rowNum) -> new Tag(
            rs.getLong("id"),
            rs.getString("tag"));

    public TagJdbcDao(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
    }

    @Override
    public List<Tag> getAll() {
        return jdbcTemplate.query("SELECT * FROM tags", ROW_MAPPER);
    }

    @Override
    public Optional<Tag> findById(final long id) {
        return jdbcTemplate.query("SELECT id, tag FROM tags WHERE id = ?", ROW_MAPPER, id).stream().findFirst();
    }

    @Override
    public Optional<Tag> findByName(final String name) {
        return jdbcTemplate.query("SELECT id, tag FROM tags WHERE tag = ?", ROW_MAPPER, name).stream().findFirst();
    }
}
