package school.sptech.dao;

import org.springframework.jdbc.core.JdbcTemplate;

public class AlertaDao {
    private final JdbcTemplate jdbcTemplate;
    
    public AlertaDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
}
