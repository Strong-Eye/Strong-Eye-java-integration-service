package school.sptech.dao;

import org.springframework.jdbc.core.JdbcTemplate;

public class LeituraDao {
    private final JdbcTemplate jdbcTemplate;

    public LeituraDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
}
