package ar.edu.itba.paw.persistence;

import java.util.Map;
import java.util.Optional;

import javax.sql.DataSource;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import ar.edu.itba.paw.models.Image;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;

@Repository
public class ImageJdbcDao implements ImageDao {
    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert jdbcInsert;

    private static final RowMapper<Image> ROW_MAPPER = (rs, rowNum) -> new Image(
            rs.getLong("id"),
            rs.getBytes("content"));

    public ImageJdbcDao(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        jdbcInsert = new SimpleJdbcInsert(ds).withTableName("images").usingGeneratedKeyColumns("id");
    }

    @Override
    public Image create(byte[] image) {
        Map<String, byte[]> data = Map.of("content", image);
        long id = jdbcInsert.executeAndReturnKey(data).longValue();
        return new Image(id, image);
    }

    @Override
    public Optional<Image> findById(long id) {
        return jdbcTemplate.query("SELECT * FROM images WHERE id = ?", ROW_MAPPER, id).stream().findFirst();
    }

    @Override
    public void delete(long id) {
        try {
            jdbcTemplate.update("DELETE FROM images WHERE id = ?", id);
        } catch (DataIntegrityViolationException e) {
            throw new InvalidEntryException("Image does not exist or is still in use", e);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
