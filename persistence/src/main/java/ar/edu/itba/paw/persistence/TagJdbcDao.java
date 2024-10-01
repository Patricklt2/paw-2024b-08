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
    private final SimpleJdbcInsert hierarchyJdbcInsert;

    private static final RowMapper<Tag> ROW_MAPPER = (rs, rowNum) -> new Tag(
            rs.getLong("id"),
            rs.getString("tag"));

    public TagJdbcDao(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        jdbcInsert = new SimpleJdbcInsert(ds).withTableName("tags").usingGeneratedKeyColumns("id");
        hierarchyJdbcInsert = new SimpleJdbcInsert(ds).withTableName("tag_hierarchy");
    }

    @Override
    @Deprecated(forRemoval = true)
    public Pagination<Tag> getAllPaginated(final int pageNum, final int pageSize) {
        final List<Tag> tags = jdbcTemplate.query("SELECT * FROM tags LIMIT ? OFFSET ?", ROW_MAPPER, pageSize,
                (pageNum - 1) * pageSize);

        final long total = Objects.requireNonNull(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM tags", Long.class));

        return new Pagination<>(tags, pageNum, pageSize, total);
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
    public void setTagHierarchy(Tag childTag, Tag categoryTag) {
        Map<String, Object> data = Map.of("tag_id", childTag.getId(), "category_id", categoryTag.getId());

        try {
            hierarchyJdbcInsert.execute(data);
        } catch (DataIntegrityViolationException e) {
            throw new InvalidEntryException("Either one of the tags does not exist or the hierarchy already exists.",
                    e);
        }
    }

    @Override
    public List<Tag> getChildTagsByParentId(final long parentTagId) {
        return jdbcTemplate.query("SELECT t.* FROM tags t " +
                "JOIN tag_hierarchy th ON t.id = th.tag_id " +
                "WHERE th.category_id = ?",
                ROW_MAPPER, parentTagId);
    }

    @Override
    public List<Tag> getTopLevelTags() {
        return jdbcTemplate.query("SELECT * FROM tags WHERE id NOT IN (SELECT tag_id FROM tag_hierarchy)", ROW_MAPPER);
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
    public void removeTagHierarchy(Tag childTag, Tag categoryTag) {
        jdbcTemplate.update("DELETE FROM tag_hierarchy th WHERE th.tag_id = ? AND th.category_id = ?", childTag.getId(),
                categoryTag.getId());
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
