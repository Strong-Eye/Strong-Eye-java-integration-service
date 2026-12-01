package school.sptech.entity;

public class Leitura {

    private String maquina;
    private String uuid;
    private Double cpu;
    private Double ram;
    private Double disco;
    // CORREÇÃO: um único valor de rede, sempre em Mbps (taxa).
    // Antes existiam "rede" (que recebia o contador acumulado de bytes) e "redeMbps" separados.
    private Double redeMbps;
    private Integer totalProcessos;
    private String dataHora;

    // O parâmetro "rede" agora DEVE ser a taxa em Mbps (o LeitorCsv já passa isso).
    public Leitura(String maquina, String uuid, Double cpu, Double ram, Double disco,
                   Double rede, Integer totalProcessos, String dataHora) {
        this.maquina = maquina;
        this.uuid = uuid;
        this.cpu = cpu;
        this.ram = ram;
        this.disco = disco;
        this.redeMbps = rede;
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
        if (nomeComponente == null) {
            return null;
        }
        switch (nomeComponente.toLowerCase()) {
            case "cpu":
                return cpu;
            case "ram":
                return ram;
            case "disco":
                return disco;
            // CORREÇÃO: todos esses nomes agora devolvem a taxa em Mbps.
            // Antes "rede" devolvia o contador bruto de bytes (ex.: 947157927500).
            case "rede":
            case "rede_mbps":
            case "upload_mbps":
            case "bytes_enviados": // mantido por compatibilidade, mas o valor é Mbps, não bytes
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

    // Mantido para não quebrar quem já chama getRede(): agora devolve Mbps.
    public Double getRede() {
        return redeMbps;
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
                ", redeMbps=" + redeMbps +
                ", totalProcessos=" + totalProcessos +
                ", dataHora='" + dataHora + '\'' +
                '}';
    }
}