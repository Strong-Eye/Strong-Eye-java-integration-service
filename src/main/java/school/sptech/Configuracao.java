package school.sptech;

public class Configuracao {

    public static String buscar(String nome) {
        String valor = System.getenv(nome);

        if (valor == null || valor.isBlank()) {
            throw new ConfiguracaoInvalidaException("Variável de ambiente " + nome + " não foi definida");
        }
        return valor;
    }

    public static String buscar(String nome, String valorPadrao) {
        String valor = System.getenv(nome);

        if (valor == null || valor.isBlank()) {
            return valorPadrao;
        }
        return valor;
    }
}
