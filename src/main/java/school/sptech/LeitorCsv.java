package school.sptech;

import school.sptech.entity.Leitura;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class LeitorCsv {

    public static List<Leitura> lerLeituras(BufferedReader leitor) throws IOException {
        List<Leitura> leituras = new ArrayList<>();

        leitor.readLine();

        String linha;
        while ((linha = leitor.readLine()) != null) {
            String[] colunas = linha.split(",");

            if (linha.isBlank() || colunas.length < 8) {
                Mensagem.mostrar("AVISO - Linha ignorada (formato inválido): " + linha);
                continue;
            }

            try {
                leituras.add(new Leitura(
                        colunas[0].trim(),
                        colunas[1].trim(),
                        paraDecimal(colunas[2]),
                        paraDecimal(colunas[3]),
                        paraDecimal(colunas[4]),
                        paraDecimal(colunas[5]),
                        paraInteiro(colunas[6]),
                        colunas[7].trim()
                ));
            } catch (NumberFormatException e) {
                Mensagem.mostrar("AVISO - Linha ignorada (número inválido): " + linha);
            }
        }

        return leituras;
    }

    private static Double paraDecimal(String texto) {
        if (estaVazio(texto)) {
            return null;
        }
        return Double.valueOf(texto.trim());
    }

    private static Integer paraInteiro(String texto) {
        if (estaVazio(texto)) {
            return null;
        }
        return Integer.valueOf(texto.trim());
    }

    private static boolean estaVazio(String texto) {
        String valor = texto.trim();
        return valor.isEmpty() || valor.equalsIgnoreCase("None");
    }
}
