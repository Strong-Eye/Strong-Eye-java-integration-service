package school.sptech.dao;

import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import school.sptech.entity.LeituraBD;

import java.sql.Timestamp;
import java.util.List;

public class LeituraDao {
    private final JdbcTemplate jdbcTemplate;

    public LeituraDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<LeituraBD> buscarPorRadar(Integer idRadar) {
        return jdbcTemplate.query("""
                        SELECT id, fk_radar, fk_componente, valor_ultima_leitura, data_leitura
                            FROM leituras_radar
                        WHERE fk_radar = ?;
                        """,
                new BeanPropertyRowMapper<>(LeituraBD.class), idRadar);
    }

    public int salvarUltimaLeitura(Integer idRadar, Integer idComponente, Double valor, Timestamp dataLeitura) {
        return jdbcTemplate.update("""
                        INSERT INTO leituras_radar (fk_radar, fk_componente, valor_ultima_leitura, data_leitura)
                        VALUES (?, ?, ?, ?)
                        ON DUPLICATE KEY UPDATE
                            valor_ultima_leitura = CASE WHEN VALUES(data_leitura) >= data_leitura
                                THEN VALUES(valor_ultima_leitura) ELSE valor_ultima_leitura END,
                            data_leitura = CASE WHEN VALUES(data_leitura) > data_leitura
                                THEN VALUES(data_leitura) ELSE data_leitura END;
                        """,
                idRadar, idComponente, valor, dataLeitura);
    }
}