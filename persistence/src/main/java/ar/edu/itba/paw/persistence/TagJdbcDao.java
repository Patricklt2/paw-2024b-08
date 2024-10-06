package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.Pagination;
import ar.edu.itba.paw.models.Tag;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.*;

@Repository
public class TagJdbcDao implements TagDao {
    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert jdbcInsert;

    private static final RowMapper<Tag> ROW_MAPPER = (rs, rowNum) -> new Tag(
            rs.getLong("id"),
            rs.getString("tag"));

    public TagJdbcDao(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        jdbcInsert = new SimpleJdbcInsert(ds).withTableName("tags").usingGeneratedKeyColumns("id");
    }

    @Override
    public List<Tag> getAll() {
        return jdbcTemplate.query("SELECT * FROM tags", ROW_MAPPER);
    }

    @Override
    public void deleteTagById(final long id) {
        jdbcTemplate.update("DELETE FROM tags WHERE id = ?", id);
    }

    @Override
    public Tag create(String tag) {
        Map<String, Object> data = Map.of("tag", tag);

        long id;

        try {
            id = ((Number) Objects.requireNonNull(jdbcInsert.executeAndReturnKeyHolder(data).getKeys()).get("id"))
                    .longValue();
        } catch (DataIntegrityViolationException e) {
            throw new InvalidEntryException("Tag with that tag already exists", e);
        }

        return new Tag(id, tag);
    }

    @Override
    public Optional<Tag> findById(final long id) {
        return jdbcTemplate.query("SELECT id, tag FROM tags WHERE id = ?", ROW_MAPPER, id).stream().findFirst();
    }

    @Override
    public Optional<Tag> findByName(final String name) {
        return jdbcTemplate.query("SELECT id, tag FROM tags WHERE tag = ?", ROW_MAPPER, name).stream().findFirst();
    }

    @Override
    public List<Tag> getTags(List<String> tags) {
        if (tags == null || tags.isEmpty()) {
            return List.of();
        }

        String placeholders = String.join(",", Collections.nCopies(tags.size(), "?"));
        String sql = String.format("SELECT DISTINCT * FROM tags WHERE tag IN ( %s )", placeholders);

        return jdbcTemplate.query(sql, ROW_MAPPER, tags.toArray());
    }
}
