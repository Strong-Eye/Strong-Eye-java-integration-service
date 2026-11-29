package school.sptech.entity;

import java.sql.Timestamp;

public class LeituraBD {
    private Integer id;
    private Integer fkRadar;
    private Integer fkComponente;
    private Double valorUltimaLeitura;
    private Timestamp dataLeitura;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getFkRadar() { return fkRadar; }
    public void setFkRadar(Integer fkRadar) { this.fkRadar = fkRadar; }

    public Integer getFkComponente() { return fkComponente; }
    public void setFkComponente(Integer fkComponente) { this.fkComponente = fkComponente; }

    public Double getValorUltimaLeitura() { return valorUltimaLeitura; }
    public void setValorUltimaLeitura(Double valorUltimaLeitura) { this.valorUltimaLeitura = valorUltimaLeitura; }

    public Timestamp getDataLeitura() { return dataLeitura; }
    public void setDataLeitura(Timestamp dataLeitura) { this.dataLeitura = dataLeitura; }
}