package school.sptech.dao;

import school.sptech.entity.Radar;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.List;

public class AlertaDao {
    private final JdbcTemplate jdbcTemplate;

    public AlertaDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Timestamp buscarUltimoAlerta(Integer idRadar, Integer idComponente) {
        return jdbcTemplate.queryForObject("""
                        SELECT MAX(data_alerta)
                            FROM alertas
                        WHERE fk_radar = ? AND fk_componente = ? AND tipo = 'limite';
                        """,
                Timestamp.class, idRadar, idComponente);
    }

    public Long inserir(Integer idRadar, Integer idComponente, String tipo,
                        Double valorLeitura, Double valorAlerta, Timestamp dataAlerta) {
        String sql = """
                INSERT IGNORE INTO alertas (fk_radar, fk_componente, tipo, valor_leitura, valor_alerta, data_alerta)
                VALUES (?, ?, ?, ?, ?, ?);
                """;
        KeyHolder chaves = new GeneratedKeyHolder();
        int linhas = jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, idRadar);
            ps.setInt(2, idComponente);
            ps.setString(3, tipo);
            setDouble(ps, 4, valorLeitura);
            setDouble(ps, 5, valorAlerta);
            ps.setTimestamp(6, dataAlerta);
            return ps;
        }, chaves);

        if (linhas == 0 || chaves.getKey() == null) {
            return null;
        }
        return chaves.getKey().longValue();
    }

    public List<Radar> listarRadaresSilenciosos(Timestamp limiteSilencio, Timestamp limiteCarencia) {
        return jdbcTemplate.query("""
                        SELECT
                            r.id,
                            r.fk_empresa,
                            r.uuid,
                            r.nome,
                            r.modelo,
                            r.status
                        FROM radares r
                        LEFT JOIN leituras_radar l
                            ON l.fk_radar = r.id
                        WHERE r.status = 1
                        GROUP BY
                            r.id,
                            r.fk_empresa,
                            r.uuid,
                            r.nome,
                            r.modelo,
                            r.status
                        HAVING (
                            MAX(l.data_leitura) IS NULL
                            OR MAX(l.data_leitura) < ?
                        )
                        AND NOT EXISTS (
                            SELECT 1
                            FROM alertas a
                            WHERE a.fk_radar = r.id
                              AND a.tipo = 'silencio'
                              AND a.data_alerta >= ?
                        );
                        """,
                new BeanPropertyRowMapper<>(Radar.class), limiteSilencio, limiteCarencia);
    }

    private static void setDouble(PreparedStatement ps, int indice, Double valor) throws SQLException {
        if (valor == null) {
            ps.setNull(indice, Types.FLOAT);
        } else {
            ps.setDouble(indice, valor);
        }
    }
}