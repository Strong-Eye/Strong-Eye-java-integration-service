package entities;

public class Parametro {

    private Integer fkComponente;
    private Integer fkRadar;
    private String nome;
    private Double valorMaximo;
    private Double valorMinimo;

    public Parametro() {
    }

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

    public Double getValorMaximo() {
        return valorMaximo;
    }

    public void setValorMaximo(Double valorMaximo) {
        this.valorMaximo = valorMaximo;
    }

    public Double getValorMinimo() {
        return valorMinimo;
    }

    public void setValorMinimo(Double valorMinimo) {
        this.valorMinimo = valorMinimo;
    }

    @Override
    public String toString() {
        return "Parametro{" +
                "componente='" + nome + '\'' +
                ", fkRadar=" + fkRadar +
                ", valorMaximo=" + valorMaximo +
                ", valorMinimo=" + valorMinimo +
                '}';
    }
}
