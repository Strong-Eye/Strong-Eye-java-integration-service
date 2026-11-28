package school.sptech.entity;

public class Parametro {
    private Integer fkComponente;
    private Integer fkRadar;
    private String nome;
    private Double valorAlerta;
    private Double valorChamado;

    public Integer getFkComponente() {
        return fkComponente;
    }

    public void setFkComponente(Integer fkComponente) {
        this.fkComponente = fkComponente;
    }

    public Integer getFkRadar() {
        return fkRadar;
    }

    public void setFkRadar(Integer fkRadar) {
        this.fkRadar = fkRadar;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public Double getValorAlerta() {
        return valorAlerta;
    }

    public void setValorMaximo(Double valorMaximo) {
        this.valorAlerta = valorMaximo;
    }

    public Double getValorChamado() {
        return valorChamado;
    }

    public void setValorChamado(Double valorChamado) {
        this.valorChamado = valorChamado;
    }

    @Override
    public String toString() {
        return "Parametro{" +
                "componente='" + nome + '\'' +
                ", fkRadar=" + fkRadar +
                ", valorAlerta=" + valorAlerta +
                ", valorChamado=" + valorChamado +
                '}';
    }
}
