package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.EmailValidation;
import ar.edu.itba.paw.models.exceptions.InvalidEntryException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Timestamp;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@Repository
public class EmailValidationJdbcDao implements EmailValidationDao {

    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert jdbcInsert;

    private static final RowMapper<EmailValidation> ROW_MAPPER = ((rs, rowNum) ->
            new EmailValidation(rs.getLong("user_id"),
            rs.getString("token"),
            rs.getTimestamp("created_at")));


    public EmailValidationJdbcDao(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        jdbcInsert = new SimpleJdbcInsert(ds).withTableName("email_validation")
                .usingGeneratedKeyColumns("created_at");
    }


    @Override
    public EmailValidation create(long id, String token){
        Map<String, Object> data = Map.of("user_id", id, "token", token);

        Timestamp timestamp;
        try {
            timestamp = ((Timestamp) Objects.requireNonNull(jdbcInsert.executeAndReturnKeyHolder(data)
                    .getKeys()).get("created_at"));
        } catch (DataIntegrityViolationException e) {
            throw new InvalidEntryException("EmailValidation for user with that ID already exists.", e);
        }

        return new EmailValidation(id, token, timestamp);
    }


    @Override
    public Optional<EmailValidation> findById(long id){
        return jdbcTemplate.query("SELECT * FROM email_validation WHERE user_id = ?",
                ROW_MAPPER, id).stream().findFirst();
    }

    @Override
    public Optional<EmailValidation> findByToken(String token){
        return jdbcTemplate.query("SELECT * FROM email_validation WHERE token = ?",
                ROW_MAPPER, token).stream().findFirst();
    }

    @Override
    public Optional<String> getToken(long id){
        return jdbcTemplate.query("SELECT token FROM email_validation WHERE user_id = ?",
                (rs, rowNum) -> rs.getString("token"),id).stream().findFirst();
    }

    @Override
    public void deleteById(long id){
        jdbcTemplate.update("DELETE FROM email_validation WHERE user_id = ?", id);
    }

    @Override
    public void deleteByToken(String token){
        jdbcTemplate.update("DELETE FROM email_validation WHERE token = ?", token);
    }
}
