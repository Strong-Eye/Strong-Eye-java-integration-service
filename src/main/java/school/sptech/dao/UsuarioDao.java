package school.sptech.dao;

import org.springframework.jdbc.core.JdbcTemplate;

public class UsuarioDao {
    private final JdbcTemplate jdbcTemplate;

    public UsuarioDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
}
