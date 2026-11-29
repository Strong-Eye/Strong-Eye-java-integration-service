package school.sptech.entity;

import java.sql.Timestamp;

public class Chamado {
    private Integer id;
    private String jiraKey;
    private Long jiraId;
    private Integer fkRadar;
    private Integer fkComponente;
    private Integer prioridade;
    private Integer status;
    private String statusJira;
    private Double valorMedido;
    private Double valorChamado;
    private Timestamp dataInicioProblema;
    private Timestamp dataCriacao;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getJiraKey() { return jiraKey; }
    public void setJiraKey(String jiraKey) { this.jiraKey = jiraKey; }

    public Long getJiraId() { return jiraId; }
    public void setJiraId(Long jiraId) { this.jiraId = jiraId; }

    public Integer getFkRadar() { return fkRadar; }
    public void setFkRadar(Integer fkRadar) { this.fkRadar = fkRadar; }

    public Integer getFkComponente() { return fkComponente; }
    public void setFkComponente(Integer fkComponente) { this.fkComponente = fkComponente; }

    public Integer getPrioridade() { return prioridade; }
    public void setPrioridade(Integer prioridade) { this.prioridade = prioridade; }

    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }

    public String getStatusJira() { return statusJira; }
    public void setStatusJira(String statusJira) { this.statusJira = statusJira; }

    public Double getValorMedido() { return valorMedido; }
    public void setValorMedido(Double valorMedido) { this.valorMedido = valorMedido; }

    public Double getValorChamado() { return valorChamado; }
    public void setValorChamado(Double valorChamado) { this.valorChamado = valorChamado; }

    public Timestamp getDataInicioProblema() { return dataInicioProblema; }
    public void setDataInicioProblema(Timestamp dataInicioProblema) { this.dataInicioProblema = dataInicioProblema; }

    public Timestamp getDataCriacao() { return dataCriacao; }
    public void setDataCriacao(Timestamp dataCriacao) { this.dataCriacao = dataCriacao; }
}