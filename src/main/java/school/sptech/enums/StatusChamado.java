package school.sptech.enums;

public enum StatusChamado {
    ABERTO(0, "Aberto", "new"),
    EM_ANDAMENTO(1, "Em andamento", "indeterminate"),
    RESOLVIDO(2, "Resolvido", "done");

    private final int codigo;
    private final String descricao;
    private final String categoriaJira;

    StatusChamado(int codigo, String descricao, String categoriaJira) {
        this.codigo = codigo;
        this.descricao = descricao;
        this.categoriaJira = categoriaJira;
    }

    public int getCodigo() {
        return codigo;
    }

    public String getDescricao() {
        return descricao;
    }

    public boolean estaEmAberto() {
        return this != RESOLVIDO;
    }

    public static StatusChamado deCodigo(Integer codigo) {
        for (StatusChamado s : values()) {
            if (codigo != null && s.codigo == codigo) {
                return s;
            }
        }
        throw new IllegalArgumentException("Código de status inválido: " + codigo);
    }

    public static StatusChamado deCategoriaJira(String categoria) {
        if (categoria != null) {
            for (StatusChamado s : values()) {
                if (s.categoriaJira.equalsIgnoreCase(categoria.trim())) {
                    return s;
                }
            }
        }
        return ABERTO;
    }
}
