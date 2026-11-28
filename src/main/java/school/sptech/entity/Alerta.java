package school.sptech.entity;

import java.sql.Timestamp;

public class Alerta {
    private Integer id;
    private Integer fk_radar;
    private Integer fk_componente;
    private String tipo;
    private Double valor_leitura;
    private Double valor_alerta;
    private Timestamp data_alerta;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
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

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public Double getValor_leitura() {
        return valor_leitura;
    }

    public void setValor_leitura(Double valor_leitura) {
        this.valor_leitura = valor_leitura;
    }

    public Double getValor_alerta() {
        return valor_alerta;
    }

    public void setValor_alerta(Double valor_alerta) {
        this.valor_alerta = valor_alerta;
    }

    public Timestamp getData_alerta() {
        return data_alerta;
    }

    public void setData_alerta(Timestamp data_alerta) {
        this.data_alerta = data_alerta;
    }

    @Override
    public String toString() {
        return "Alerta{" +
                "id=" + id +
                ", fk_radar=" + fk_radar +
                ", fk_componente=" + fk_componente +
                ", tipo='" + tipo + '\'' +
                ", valor_leitura=" + valor_leitura +
                ", valor_alerta=" + valor_alerta +
                ", data_alerta=" + data_alerta +
                '}';
    }
}
