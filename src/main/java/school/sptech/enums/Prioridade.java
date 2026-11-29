package school.sptech.enums;

import java.text.Normalizer;

/**
 * Prioridade do chamado. O código é o que fica gravado no banco (colunas prioridade
 * de chamados e de prazos_sla): 1 = mais urgente, assim ORDER BY prioridade ordena do mais crítico.
 */
public enum Prioridade {

    ALTA(1, "Alta", "highest", "high", "mais alta", "alta"),
    MEDIA(2, "Média", "medium", "media"),
    BAIXA(3, "Baixa", "low", "lowest", "baixa", "mais baixa");

    private final int codigo;
    private final String descricao;
    private final String[] nomesNoJira;

    Prioridade(int codigo, String descricao, String... nomesNoJira) {
        this.codigo = codigo;
        this.descricao = descricao;
        this.nomesNoJira = nomesNoJira;
    }

    public int getCodigo() {
        return codigo;
    }

    public String getDescricao() {
        return descricao;
    }

    /** Código gravado no banco para a prioridade. Lança exceção se o código não existir. */
    public static Prioridade deCodigo(Integer codigo) {
        for (Prioridade p : values()) {
            if (codigo != null && p.codigo == codigo) {
                return p;
            }
        }
        throw new IllegalArgumentException("Código de prioridade inválido: " + codigo);
    }

    /**
     * Converte o nome da prioridade do Jira (inglês ou português, com ou sem acento).
     * Nome desconhecido ou vazio vira MEDIA.
     */
    public static Prioridade deNomeJira(String nome) {
        if (nome == null) {
            return MEDIA;
        }
        String normalizado = Normalizer.normalize(nome, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .trim()
                .toLowerCase();
        for (Prioridade p : values()) {
            for (String nomeJira : p.nomesNoJira) {
                if (nomeJira.equals(normalizado)) {
                    return p;
                }
            }
        }
        return MEDIA;
    }
}
