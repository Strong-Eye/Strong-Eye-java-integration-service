package school.sptech.dao;

import school.sptech.entity.Componente;
import school.sptech.entity.Parametro;
import school.sptech.entity.Radar;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

public class RadarDao {
    private final JdbcTemplate jdbcTemplate;

    public RadarDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Radar> listarRadaresAtivos(Integer idEmpresa) {
        return jdbcTemplate.query(
                "SELECT id, fk_empresa, uuid, nome, modelo, status\n" +
                        "FROM radares\n" +
                        "WHERE fk_empresa = ? AND status = 1;",
                new BeanPropertyRowMapper<>(Radar.class), idEmpresa);
    }

    public Radar buscarPorUuid(String uuid) {
        List<Radar> radares = jdbcTemplate.query(
                "SELECT id, fk_empresa, uuid, nome, modelo, status\n" +
                        "FROM radares\n" +
                        "WHERE uuid = ?;",
                new BeanPropertyRowMapper<>(Radar.class), uuid);

        if (radares.isEmpty()) {
            return null;
        }
        return radares.get(0);
    }

    public List<Parametro> buscarParametros(Integer idRadar) {
        return jdbcTemplate.query("""
                            SELECT p.fk_componente, p.fk_radar, c.nome, p.valor_alerta, p.valor_chamado
                                FROM parametros p
                                INNER JOIN componentes c ON c.id = p.fk_componente
                            WHERE p.fk_radar = ?;
                        """,
                new BeanPropertyRowMapper<>(Parametro.class), idRadar);
    }

    public List<Componente> listarComponentes() {
        return jdbcTemplate.query(
                "SELECT id, nome FROM componentes;",
                new BeanPropertyRowMapper<>(Componente.class));
    }
}