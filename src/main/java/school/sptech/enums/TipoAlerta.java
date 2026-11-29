package school.sptech.enums;

public enum TipoAlerta {
    LIMITE("limite"),
    SILENCIO("silencio");

    private final String valor;

    TipoAlerta(String valor) {
        this.valor = valor;
    }

    public String getValor() {
        return valor;
    }

    public static TipoAlerta deValor(String valor) {
        for (TipoAlerta t : values()) {
            if (t.valor.equalsIgnoreCase(valor == null ? "" : valor.trim())) {
                return t;
            }
        }
        throw new IllegalArgumentException("Tipo de alerta inválido: " + valor);
    }
}
