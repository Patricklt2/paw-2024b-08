package ar.edu.itba.paw.persistence;

import org.springframework.jdbc.core.JdbcTemplate;

public class JdbcTestUtils {
    public static int countRowsInTableWhere(JdbcTemplate jdbcTemplate, String table, String where) {
        Integer count = jdbcTemplate.queryForObject(String.format("SELECT COUNT(*) FROM %s WHERE %s", table, where),
                Integer.class);
        return count != null ? count : 0;
    }

    public static void deleteFromTables(JdbcTemplate jdbcTemplate, String... tables) {
        for (String table : tables) {
            jdbcTemplate.execute(String.format("DELETE FROM %s", table));
        }
    }
}
