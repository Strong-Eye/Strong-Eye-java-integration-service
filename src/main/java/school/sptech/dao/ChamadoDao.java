package school.sptech.dao;

import school.sptech.entity.Chamado;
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

public class ChamadoDao {
    private final JdbcTemplate jdbcTemplate;

    public ChamadoDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Chamado buscarAberto(Integer idRadar, Integer idComponente) {
        List<Chamado> chamados = jdbcTemplate.query("""
                        SELECT id, jira_key, jira_id, fk_radar, fk_componente, prioridade, status, status_jira,
                               valor_medido, valor_chamado, data_inicio_problema, data_criacao
                            FROM chamados
                        WHERE fk_radar = ? AND fk_componente = ? AND status < 2
                        LIMIT 1;
                        """,
                new BeanPropertyRowMapper<>(Chamado.class), idRadar, idComponente);

        if (chamados.isEmpty()) {
            return null;
        }
        return chamados.get(0);
    }

    public Long inserir(Chamado c) {
        String sql = """
                INSERT INTO chamados (jira_key, jira_id, fk_radar, fk_componente, prioridade, status,
                                      status_jira, valor_medido, valor_chamado, data_inicio_problema,
                                      data_criacao, data_atualizacao)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);
                """;
        KeyHolder chaves = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, c.getJiraKey());
            ps.setLong(2, c.getJiraId());
            ps.setInt(3, c.getFkRadar());
            ps.setInt(4, c.getFkComponente());
            ps.setInt(5, c.getPrioridade());
            ps.setInt(6, c.getStatus());
            ps.setString(7, c.getStatusJira());
            setDouble(ps, 8, c.getValorMedido());
            setDouble(ps, 9, c.getValorChamado());
            ps.setTimestamp(10, c.getDataInicioProblema());
            ps.setTimestamp(11, c.getDataCriacao());
            ps.setTimestamp(12, c.getDataCriacao());   // data_atualizacao inicial
            return ps;
        }, chaves);
        return chaves.getKey().longValue();
    }

    public int vincularAlertas(Integer idChamado, Integer idRadar, Integer idComponente, Timestamp desde) {
        return jdbcTemplate.update("""
                        INSERT IGNORE INTO alertas_chamados (fk_alerta, fk_chamado)
                        SELECT a.id, ?
                            FROM alertas a
                        WHERE a.fk_radar = ? AND a.fk_componente = ? AND a.data_alerta >= ?;
                        """,
                idChamado, idRadar, idComponente, desde);
    }

    public int atualizarDoJira(Long jiraId, Integer status, String statusJira, Integer prioridade,
                               String responsavelEmail, Timestamp dataAssumido,
                               Timestamp dataResolucao, Timestamp dataAtualizacao) {
        return jdbcTemplate.update("""
                        UPDATE chamados
                            SET status = ?, status_jira = ?, prioridade = ?,
                                fk_usuario_responsavel = (SELECT u.id FROM usuarios u
                                                          WHERE LOWER(TRIM(u.email)) = LOWER(TRIM(?))),
                                data_assumido = COALESCE(data_assumido, ?),
                                data_resolucao = ?, data_atualizacao = ?
                        WHERE jira_id = ?;
                        """,
                status, statusJira, prioridade, responsavelEmail,
                dataAssumido, dataResolucao, dataAtualizacao, jiraId);
    }

    /**
     * Atribui responsável por id do chamado. Usa COALESCE para data_assumido
     * para preservar data da primeira atribuição quando aplicável.
     */
    public int atribuirResponsavelPorId(Integer idChamado, Integer idUsuario, Timestamp dataAssumido, Timestamp dataAtualizacao) {
        return jdbcTemplate.update("""
                        UPDATE chamados
                            SET fk_usuario_responsavel = ?,
                                data_assumido = COALESCE(data_assumido, ?),
                                data_atualizacao = ?
                        WHERE id = ?;
                        """,
                idUsuario, dataAssumido, dataAtualizacao, idChamado);
    }

    /**
     * Atribui responsável por e-mail (procura usuário pelo email).
     */
    public int atribuirResponsavelPorEmail(Integer idChamado, String email, Timestamp dataAssumido, Timestamp dataAtualizacao) {
        return jdbcTemplate.update("""
                        UPDATE chamados
                            SET fk_usuario_responsavel = (SELECT u.id FROM usuarios u WHERE LOWER(TRIM(u.email)) = LOWER(TRIM(?))),
                                data_assumido = COALESCE(data_assumido, ?),
                                data_atualizacao = ?
                        WHERE id = ?;
                        """,
                email, dataAssumido, dataAtualizacao, idChamado);
    }

    // Atualiza campos locais do chamado baseado em leitura (quando não queremos alterar valor_medido)
    public int atualizarPorId(Integer idChamado, Integer status, String statusJira, String responsavelEmail,
                              Timestamp dataAssumido, Timestamp dataResolucao, Timestamp dataAtualizacao) {
        return jdbcTemplate.update("""
                        UPDATE chamados
                            SET status = ?, status_jira = ?,
                                fk_usuario_responsavel = (SELECT u.id FROM usuarios u
                                                          WHERE LOWER(TRIM(u.email)) = LOWER(TRIM(?))),
                                data_assumido = COALESCE(data_assumido, ?),
                                data_resolucao = ?, data_atualizacao = ?
                        WHERE id = ?;
                        """,
                status, statusJira, responsavelEmail,
                dataAssumido, dataResolucao, dataAtualizacao, idChamado);
    }

    private static void setDouble(PreparedStatement ps, int indice, Double valor) throws SQLException {
        if (valor == null) {
            ps.setNull(indice, Types.FLOAT);
        } else {
            ps.setDouble(indice, valor);
        }
    }
}
