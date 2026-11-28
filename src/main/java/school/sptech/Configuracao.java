package school.sptech;

import io.github.cdimascio.dotenv.Dotenv;
import school.sptech.exception.ConfiguracaoInvalidaException;

public class Configuracao {

    private static final Dotenv DOTENV = Dotenv.configure()
            .ignoreIfMissing()
            .load();

    public static String buscar(String nome) {
        String valor = System.getenv(nome);
        if (valor == null || valor.isBlank()) {
            valor = DOTENV.get(nome);
        }

        if (valor == null || valor.isBlank()) {
            throw new ConfiguracaoInvalidaException("Variável de ambiente " + nome + " não foi definida");
        }
        return valor;
    }

    public static String buscar(String nome, String valorPadrao) {
        String valor = System.getenv(nome);

        if (valor == null || valor.isBlank()) {
            valor = DOTENV.get(nome);
        }

        if (valor == null || valor.isBlank()) {
            return valorPadrao;
        }
        return valor;
    }
}
