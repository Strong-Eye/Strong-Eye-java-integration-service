package school.sptech;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Mensagem {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    public static void mostrar(String texto) {
        System.out.println(texto);
    }

    public static void mostrarDigitando(String texto) {
        for (char letra : texto.toCharArray()) {
            System.out.print(letra);
            esperar(4);
        }
        System.out.println();
        esperar(300);
    }

    public static void separador() {
        mostrar("-------------------------------------------");
    }

    public static String dataHoraAtual() {
        return LocalDateTime.now().format(FORMATO_DATA);
    }

    private static void esperar(int milissegundos) {
        try {
            Thread.sleep(milissegundos);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
