package school.sptech;

import school.sptech.entity.Leitura;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

public class LeitorCsv {

    // CORREÇÃO: índices das colunas em constantes, conforme o cabeçalho real do CSV (12 colunas):
    // maquina;uuid;cpu;ram;disco;bytes_enviados_inicio;bytes_enviados_fim;intervalo_seg;
    // total_processos;total_threads;top_processos;data_hora
    private static final int COL_MAQUINA = 0;
    private static final int COL_UUID = 1;
    private static final int COL_CPU = 2;
    private static final int COL_RAM = 3;
    private static final int COL_DISCO = 4;
    private static final int COL_BYTES_INICIO = 5;
    private static final int COL_BYTES_FIM = 6;
    private static final int COL_INTERVALO = 7;
    private static final int COL_TOTAL_PROCESSOS = 8;
    private static final int COL_TOTAL_THREADS = 9;   // CORREÇÃO: antes era tratada como parte de top_processos
    private static final int COL_TOP_PROCESSOS = 10;
    private static final int COL_DATA_HORA = 11;
    private static final int TOTAL_COLUNAS = 12;

    // CORREÇÃO: limite único (antes havia 12000 num bloco e 10000 em outro)
    private static final double MAX_MBPS = 10_000.0;

    public static List<Leitura> lerLeituras(BufferedReader leitor) throws IOException {
        List<Leitura> leituras = new ArrayList<>();

        // pula o cabeçalho
        leitor.readLine();

        String linha;
        while ((linha = leitor.readLine()) != null) {
            // CORREÇÃO: checa linha em branco ANTES do split
            if (linha.isBlank()) {
                continue;
            }

            String[] colunas = linha.split(";", -1);

            // CORREÇÃO: exige as 12 colunas reais (antes aceitava 9+ e deslocava campos)
            if (colunas.length < TOTAL_COLUNAS) {
                Mensagem.mostrar("AVISO - Linha ignorada (formato inválido): " + linha);
                continue;
            }

            try {
                String maquina = colunas[COL_MAQUINA].trim();
                String uuid = colunas[COL_UUID].trim();
                Double cpu = paraDecimal(colunas[COL_CPU]);
                Double ram = paraDecimal(colunas[COL_RAM]);
                Double disco = paraDecimal(colunas[COL_DISCO]);

                Double bytesInicio = parseNumeroSeguro(colunas[COL_BYTES_INICIO]);
                Double bytesFim = parseNumeroSeguro(colunas[COL_BYTES_FIM]);
                Double intervalo = parseNumeroSeguro(colunas[COL_INTERVALO]);

                Integer totalProcessos = paraInteiro(colunas[COL_TOTAL_PROCESSOS]);
                // CORREÇÃO: threads e top_processos agora são lidos das colunas certas.
                // Não são passados ao construtor porque Leitura (do jeito que me mostrou) não os recebe.
                Integer totalThreads = paraInteiro(colunas[COL_TOTAL_THREADS]);
                String topProcessos = colunas[COL_TOP_PROCESSOS].trim();
                String dataHora = colunas[COL_DATA_HORA].trim();

                Double redeMbps = calcularRedeMbps(uuid, dataHora, bytesInicio, bytesFim, intervalo);

                // BUG PRINCIPAL CORRIGIDO: antes passava "bytesFim" (contador acumulado, ex.: 947157927500)
                // na posição 6 do construtor, e era isso que acabava como "upload_mbps".
                // Agora a posição recebe a taxa calculada em Mbps.
                // OBS: se o parâmetro 6 de Leitura tiver outro significado (ex.: "bytesEnviados"),
                // ajuste a classe Leitura para que esse campo seja o upload_mbps.
                Leitura leituraObj = new Leitura(
                        maquina,
                        uuid,
                        cpu,
                        ram,
                        disco,
                        redeMbps,
                        totalProcessos,
                        dataHora
                );
                leituraObj.setRedeMbps(redeMbps);

                if (redeMbps == null) {
                    Mensagem.mostrar(String.format(
                            "AVISO - Leitura %s em %s -> rede_mbps inválido (bytesInicio=%s bytesFim=%s intervalo=%s)",
                            uuid, dataHora, bytesInicio, bytesFim, intervalo));
                }
                // CORREÇÃO: removido o segundo "if (redeMbps > MAX_MBPS)", que era redundante:
                // o limite já é aplicado dentro de calcularRedeMbps.

                leituras.add(leituraObj);
            } catch (NumberFormatException e) {
                Mensagem.mostrar("AVISO - Linha ignorada (número inválido): " + linha);
            }
        }

        return leituras;
    }

    /**
     * Calcula a taxa de upload em Mbps a partir do contador de bytes no início e no fim do intervalo.
     * Retorna null se os dados forem inválidos ou o valor ficar fora do limite sensato.
     */
    private static Double calcularRedeMbps(String uuid, String dataHora,
                                           Double bytesInicio, Double bytesFim, Double intervalo) {
        if (bytesInicio == null || bytesFim == null || intervalo == null) {
            return null;
        }

        double delta = bytesFim - bytesInicio;

        if (delta < 0) {
            Mensagem.mostrar("AVISO - Leitura " + uuid + " em " + dataHora + " -> contador reiniciado (delta<0)");
            return null;
        }
        if (intervalo <= 0.0) {
            Mensagem.mostrar("AVISO - Leitura " + uuid + " em " + dataHora + " -> intervalo inválido: " + intervalo);
            return null;
        }

        double bytesPorSegundo = delta / intervalo;
        double mbps = (bytesPorSegundo * 8.0) / 1_000_000.0;

        if (mbps > MAX_MBPS) {
            Mensagem.mostrar("AVISO - Leitura " + uuid + " em " + dataHora
                    + " -> valor fora do limite: mbps=" + mbps + " bytes/s=" + bytesPorSegundo);
            registrarLeituraProblematica(uuid, dataHora, bytesInicio, bytesFim, intervalo, delta, bytesPorSegundo, mbps);
            return null;
        }

        return Math.round(mbps * 1000.0) / 1000.0; // 3 casas decimais
    }

    private static void registrarLeituraProblematica(String uuid, String dataHora,
                                                     Double bytesInicio, Double bytesFim, Double intervalo,
                                                     double delta, double bytesPorSegundo, double mbps) {
        try {
            Path logsDir = Paths.get("logs");
            if (!Files.exists(logsDir)) {
                Files.createDirectories(logsDir);
            }
            Path arquivo = logsDir.resolve("problematic-readings.log");
            String registro = String.format(
                    "%s | uuid=%s | data=%s | bytesInicio=%s | bytesFim=%s | intervalo=%s | delta=%s | bytes/s=%.3f | mbps=%.3f%n",
                    OffsetDateTime.now(), uuid, dataHora, bytesInicio, bytesFim, intervalo, delta, bytesPorSegundo, mbps);
            Files.writeString(arquivo, registro, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (Exception ignorado) {
            // log é opcional: falha aqui não pode derrubar a leitura
        }
    }

    private static Double paraDecimal(String texto) {
        if (estaVazio(texto)) {
            return null;
        }
        // CORREÇÃO: usa o parser seguro (aceita vírgula ou ponto decimal)
        return parseNumeroSeguro(texto);
    }

    /**
     * CORREÇÃO: antes fazia replaceAll(",", ""), que transformava "0,25" em "25" e "1234,5" em "12345".
     * Agora identifica qual separador é o decimal.
     */
    private static Double parseNumeroSeguro(String texto) {
        if (texto == null) return null;
        String s = texto.trim();
        if (s.isEmpty() || s.equalsIgnoreCase("None")) return null;

        // remove aspas
        if (s.length() >= 2
                && ((s.startsWith("\"") && s.endsWith("\"")) || (s.startsWith("'") && s.endsWith("'")))) {
            s = s.substring(1, s.length() - 1);
        }

        // remove espaços e NBSP
        s = s.replace("\u00A0", "").replaceAll("\\s+", "");

        int ultimaVirgula = s.lastIndexOf(',');
        int ultimoPonto = s.lastIndexOf('.');

        if (ultimaVirgula >= 0 && ultimoPonto >= 0) {
            if (ultimaVirgula > ultimoPonto) {
                s = s.replace(".", "").replace(',', '.'); // 1.234,56
            } else {
                s = s.replace(",", "");                    // 1,234.56
            }
        } else if (ultimaVirgula >= 0) {
            s = s.replace(',', '.');                       // 1234,5
        }

        try {
            return Double.parseDouble(s);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static Integer paraInteiro(String texto) {
        if (estaVazio(texto)) {
            return null;
        }
        return Integer.valueOf(texto.trim());
    }

    private static boolean estaVazio(String texto) {
        // CORREÇÃO: protege contra null (antes dava NullPointerException)
        if (texto == null) return true;
        String valor = texto.trim();
        return valor.isEmpty() || valor.equalsIgnoreCase("None");
    }
}