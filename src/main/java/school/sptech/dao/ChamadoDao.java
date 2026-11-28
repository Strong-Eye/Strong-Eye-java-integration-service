package school.sptech.dao;

import org.springframework.jdbc.core.JdbcTemplate;

public class ChamadoDao {
    private final JdbcTemplate jdbcTemplate;

    public ChamadoDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
}
