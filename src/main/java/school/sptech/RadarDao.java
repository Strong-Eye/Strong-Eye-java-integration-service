package school.sptech;

import entities.Parametro;
import entities.Radar;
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
                "SELECT id, fk_empresa, uuid, modelo, status FROM radares WHERE fk_empresa = ? AND status = 1",
                new BeanPropertyRowMapper<>(Radar.class), idEmpresa);
    }

    public Radar buscarPorUuid(String uuid) {
        List<Radar> radares = jdbcTemplate.query(
                "SELECT id, fk_empresa, uuid, modelo, status FROM radares WHERE uuid = ?",
                new BeanPropertyRowMapper<>(Radar.class), uuid);

        if (radares.isEmpty()) {
            return null;
        }
        return radares.get(0);
    }

    public List<Parametro> buscarParametros(Integer idRadar) {
        return jdbcTemplate.query("""
                        SELECT p.fk_componente, p.fk_radar, c.nome, p.valor_maximo, p.valor_minimo
                        FROM parametros p
                        INNER JOIN componentes c ON p.fk_componente = c.id
                        WHERE p.fk_radar = ?
                        """,
                new BeanPropertyRowMapper<>(Parametro.class), idRadar);
    }
}
