package entities;

public class Radar {

    private Integer id;
    private Integer fkEmpresa;
    private String uuid;
    private String modelo;
    private Integer status;

    public Radar() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getFkEmpresa() {
        return fkEmpresa;
    }

    public void setFkEmpresa(Integer fkEmpresa) {
        this.fkEmpresa = fkEmpresa;
    }

    public String getUuid() {
        return uuid;
    }

    public void setUuid(String uuid) {
        this.uuid = uuid;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Radar{" +
                "id=" + id +
                ", fkEmpresa=" + fkEmpresa +
                ", uuid='" + uuid + '\'' +
                ", modelo='" + modelo + '\'' +
                ", status=" + status +
                '}';
    }
}
