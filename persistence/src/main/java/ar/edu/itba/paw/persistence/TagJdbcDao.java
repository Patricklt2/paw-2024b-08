package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.Pagination;
import ar.edu.itba.paw.models.Tag;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.List;
import java.util.Objects;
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
    public Pagination<Tag> getAllPaginated(final int pageNum, final int pageSize){
        final List<Tag> tags = jdbcTemplate.query("SELECT * FROM tags LIMIT ? OFFSET ?", ROW_MAPPER, pageSize,
                (pageNum - 1) * pageSize);

        final long total = Objects.requireNonNull(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM tags", Long.class));

        return new Pagination<>(tags, pageNum, pageSize, total);
    }

    @Override
    public List<Tag> getChildTagsByParentId(final long parentTagId){
        return jdbcTemplate.query("SELECT t.* FROM tags t " +
                        "JOIN tag_hierarchy th ON t.id = th.tag_id " +
                        "WHERE th.category_id = ?",
                ROW_MAPPER, parentTagId);
    }

    @Override
    public Optional<Tag> findById(final long id) {
        return jdbcTemplate.query("SELECT id, tag FROM tags WHERE id = ?", ROW_MAPPER, id).stream().findFirst();
    }

    @Override
    public Optional<Tag> findByName(final String name) {
        return jdbcTemplate.query("SELECT id, tag FROM tags WHERE tag = ?", ROW_MAPPER, name).stream().findFirst();
    }

    //Everything below this line is deprecated and will be deleted in the near future

    @Override
    @Deprecated
    public List<Tag> getAll() {
        return jdbcTemplate.query("SELECT * FROM tags", ROW_MAPPER);
    }

}
