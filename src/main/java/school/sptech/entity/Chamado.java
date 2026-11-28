package school.sptech.entity;

import java.sql.Timestamp;

public class Chamado {
    private Integer id;
    private String jira_key;
    private Long jira_id;
    private Integer fk_radar;
    private Integer fk_componente;
    private Integer fk_usuario_responsavel;
    private Integer prioridade;
    private Integer status;
    private String status_jira;
    private Double valor_medido;
    private Double valor_chamado;
    private Timestamp data_inicio_problema;
    private Timestamp data_criacao;
    private Timestamp data_assumido;
    private Timestamp data_resolucao;
    private Timestamp data_atualizacao;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getJira_key() {
        return jira_key;
    }

    public void setJira_key(String jira_key) {
        this.jira_key = jira_key;
    }

    public Long getJira_id() {
        return jira_id;
    }

    public void setJira_id(Long jira_id) {
        this.jira_id = jira_id;
    }

    public Integer getFk_radar() {
        return fk_radar;
    }

    public void setFk_radar(Integer fk_radar) {
        this.fk_radar = fk_radar;
    }

    public Integer getFk_componente() {
        return fk_componente;
    }

    public void setFk_componente(Integer fk_componente) {
        this.fk_componente = fk_componente;
    }

    public Integer getFk_usuario_responsavel() {
        return fk_usuario_responsavel;
    }

    public void setFk_usuario_responsavel(Integer fk_usuario_responsavel) {
        this.fk_usuario_responsavel = fk_usuario_responsavel;
    }

    public Integer getPrioridade() {
        return prioridade;
    }

    public void setPrioridade(Integer prioridade) {
        this.prioridade = prioridade;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getStatus_jira() {
        return status_jira;
    }

    public void setStatus_jira(String status_jira) {
        this.status_jira = status_jira;
    }

    public Double getValor_medido() {
        return valor_medido;
    }

    public void setValor_medido(Double valor_medido) {
        this.valor_medido = valor_medido;
    }

    public Double getValor_chamado() {
        return valor_chamado;
    }

    public void setValor_chamado(Double valor_chamado) {
        this.valor_chamado = valor_chamado;
    }

    public Timestamp getData_inicio_problema() {
        return data_inicio_problema;
    }

    public void setData_inicio_problema(Timestamp data_inicio_problema) {
        this.data_inicio_problema = data_inicio_problema;
    }

    public Timestamp getData_criacao() {
        return data_criacao;
    }

    public void setData_criacao(Timestamp data_criacao) {
        this.data_criacao = data_criacao;
    }

    public Timestamp getData_assumido() {
        return data_assumido;
    }

    public void setData_assumido(Timestamp data_assumido) {
        this.data_assumido = data_assumido;
    }

    public Timestamp getData_resolucao() {
        return data_resolucao;
    }

    public void setData_resolucao(Timestamp data_resolucao) {
        this.data_resolucao = data_resolucao;
    }

    public Timestamp getData_atualizacao() {
        return data_atualizacao;
    }

    public void setData_atualizacao(Timestamp data_atualizacao) {
        this.data_atualizacao = data_atualizacao;
    }

    @Override
    public String toString() {
        return "Chamado{" +
                "id=" + id +
                ", jira_key='" + jira_key + '\'' +
                ", jira_id=" + jira_id +
                ", fk_radar=" + fk_radar +
                ", fk_componente=" + fk_componente +
                ", fk_usuario_responsavel=" + fk_usuario_responsavel +
                ", prioridade=" + prioridade +
                ", status=" + status +
                ", status_jira='" + status_jira + '\'' +
                ", valor_medido=" + valor_medido +
                ", valor_chamado=" + valor_chamado +
                ", data_inicio_problema=" + data_inicio_problema +
                ", data_criacao=" + data_criacao +
                ", data_assumido=" + data_assumido +
                ", data_resolucao=" + data_resolucao +
                ", data_atualizacao=" + data_atualizacao +
                '}';
    }
}
