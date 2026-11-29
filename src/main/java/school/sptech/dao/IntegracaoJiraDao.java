package school.sptech.dao;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import school.sptech.entity.EmpresaIntegracaoJira;

public class IntegracaoJiraDao {
    private final JdbcTemplate jdbcTemplate;

    public IntegracaoJiraDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public EmpresaIntegracaoJira buscarPorEmpresa(Integer idEmpresa) {
        try {
            return jdbcTemplate.queryForObject("""
                    SELECT id, fk_empresa AS fkEmpresa, jira_base_url AS jiraBaseUrl,
                           jira_email AS jiraEmail, jira_api_token AS jiraApiToken,
                           jira_project_key AS jiraProjectKey, jira_issue_type AS jiraIssueType,
                           NULL AS jiraSyncJql,
                           data_cadastro AS dataCadastro, data_atualizacao AS dataAtualizacao
                    FROM integracao_jira
                    WHERE fk_empresa = ?
                    LIMIT 1
                    """, new BeanPropertyRowMapper<>(EmpresaIntegracaoJira.class), idEmpresa);
        } catch (org.springframework.dao.EmptyResultDataAccessException e) {
            return null;
        }
    }

    public java.util.List<Integer> listarEmpresasIntegradas() {
        return jdbcTemplate.queryForList("SELECT fk_empresa FROM integracao_jira", Integer.class);
    }
}
