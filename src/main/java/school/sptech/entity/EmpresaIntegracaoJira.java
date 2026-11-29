package school.sptech.entity;

import java.sql.Timestamp;

public class EmpresaIntegracaoJira {
    private Integer id;
    private Integer fkEmpresa;
    private String jiraBaseUrl;
    private String jiraEmail;
    private String jiraApiToken;
    private String jiraProjectKey;
    private String jiraIssueType;
    private String jiraSyncJql;
    private Timestamp dataCadastro;
    private Timestamp dataAtualizacao;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getFkEmpresa() { return fkEmpresa; }
    public void setFkEmpresa(Integer fkEmpresa) { this.fkEmpresa = fkEmpresa; }

    public String getJiraBaseUrl() { return jiraBaseUrl; }
    public void setJiraBaseUrl(String jiraBaseUrl) { this.jiraBaseUrl = jiraBaseUrl; }

    public String getJiraEmail() { return jiraEmail; }
    public void setJiraEmail(String jiraEmail) { this.jiraEmail = jiraEmail; }

    public String getJiraApiToken() { return jiraApiToken; }
    public void setJiraApiToken(String jiraApiToken) { this.jiraApiToken = jiraApiToken; }

    public String getJiraProjectKey() { return jiraProjectKey; }
    public void setJiraProjectKey(String jiraProjectKey) { this.jiraProjectKey = jiraProjectKey; }

    public String getJiraIssueType() { return jiraIssueType; }
    public void setJiraIssueType(String jiraIssueType) { this.jiraIssueType = jiraIssueType; }

    public String getJiraSyncJql() { return jiraSyncJql; }
    public void setJiraSyncJql(String jiraSyncJql) { this.jiraSyncJql = jiraSyncJql; }

    public Timestamp getDataCadastro() { return dataCadastro; }
    public void setDataCadastro(Timestamp dataCadastro) { this.dataCadastro = dataCadastro; }

    public Timestamp getDataAtualizacao() { return dataAtualizacao; }
    public void setDataAtualizacao(Timestamp dataAtualizacao) { this.dataAtualizacao = dataAtualizacao; }
}
