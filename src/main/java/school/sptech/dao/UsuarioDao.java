package school.sptech.dao;

import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

public class UsuarioDao {
    private final JdbcTemplate jdbcTemplate;

    public UsuarioDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public java.util.List<school.sptech.entity.Usuario> listarGestores(Integer idEmpresa) {
        return jdbcTemplate.query("""
                        SELECT u.id, u.nome, u.email
                            FROM usuarios u
                            JOIN codigo_ativacao ca ON ca.id = u.fk_codigo_ativacao
                            JOIN cargos c ON c.id = ca.fk_cargo
                        WHERE c.nome = 'Gestor' AND ca.fk_empresa = ?;
                        """,
                new org.springframework.jdbc.core.BeanPropertyRowMapper<>(school.sptech.entity.Usuario.class), idEmpresa);
    }
}
