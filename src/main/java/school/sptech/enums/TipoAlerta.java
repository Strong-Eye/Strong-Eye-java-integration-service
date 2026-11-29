package school.sptech.enums;

/** Tipo do alerta. O valor é o texto gravado em alertas.tipo. */
public enum TipoAlerta {

    /** Leitura chegou perto do limite (valor_alerta). */
    LIMITE("limite"),

    /** Radar parou de enviar leituras. */
    SILENCIO("silencio");

    private final String valor;

    TipoAlerta(String valor) {
        this.valor = valor;
    }

    public String getValor() {
        return valor;
    }

    /** Texto gravado no banco. Lança exceção se o valor não existir. */
    public static TipoAlerta deValor(String valor) {
        for (TipoAlerta t : values()) {
            if (t.valor.equalsIgnoreCase(valor == null ? "" : valor.trim())) {
                return t;
            }
        }
        throw new IllegalArgumentException("Tipo de alerta inválido: " + valor);
    }
}
