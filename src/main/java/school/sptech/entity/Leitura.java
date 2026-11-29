package school.sptech.entity;

public class Leitura {

    private String maquina;
    private String uuid;
    private Double cpu;
    private Double ram;
    private Double disco;
    private Double rede;
    private Double redeMbps;
    private Integer totalProcessos;
    private String dataHora;

    public Leitura(String maquina, String uuid, Double cpu, Double ram, Double disco,
                   Double rede, Integer totalProcessos, String dataHora) {
        this.maquina = maquina;
        this.uuid = uuid;
        this.cpu = cpu;
        this.ram = ram;
        this.disco = disco;
        this.rede = rede;
        this.totalProcessos = totalProcessos;
        this.dataHora = dataHora;
    }

    public void setRedeMbps(Double redeMbps) {
        this.redeMbps = redeMbps;
    }

    public Double getRedeMbps() {
        return redeMbps;
    }

    public Double getValorPorComponente(String nomeComponente) {
        switch (nomeComponente.toLowerCase()) {
            case "cpu":
                return cpu;
            case "ram":
                return ram;
            case "disco":
                return disco;
            case "rede":
                return rede;
            case "bytes_enviados" :
            case "rede_mbps":
                return redeMbps;
            default:
                return null;
        }
    }

    public String getMaquina() {
        return maquina;
    }

    public String getUuid() {
        return uuid;
    }

    public Double getCpu() {
        return cpu;
    }

    public Double getRam() {
        return ram;
    }

    public Double getDisco() {
        return disco;
    }

    public Double getRede() {
        return rede;
    }

    public Integer getTotalProcessos() {
        return totalProcessos;
    }

    public String getDataHora() {
        return dataHora;
    }

    @Override
    public String toString() {
        return "Leitura{" +
                "maquina='" + maquina + '\'' +
                ", uuid='" + uuid + '\'' +
                ", cpu=" + cpu +
                ", ram=" + ram +
                ", disco=" + disco +
                ", rede=" + rede +
                ", totalProcessos=" + totalProcessos +
                ", dataHora='" + dataHora + '\'' +
                '}';
    }
}
