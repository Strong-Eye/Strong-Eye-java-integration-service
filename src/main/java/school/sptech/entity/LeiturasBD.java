package school.sptech.entity;

import java.sql.Timestamp;

public class LeiturasBD {
    private Integer fk_radar;
    private Integer fk_componente;
    private Double valor;
    private Timestamp data_leitura;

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

    public Double getValor() {
        return valor;
    }

    public void setValor(Double valor) {
        this.valor = valor;
    }

    public Timestamp getData_leitura() {
        return data_leitura;
    }

    public void setData_leitura(Timestamp data_leitura) {
        this.data_leitura = data_leitura;
    }

    @Override
    public String toString() {
        return "LeiturasBD{" +
                "fk_radar=" + fk_radar +
                ", fk_componente=" + fk_componente +
                ", valor=" + valor +
                ", data_leitura=" + data_leitura +
                '}';
    }
}
