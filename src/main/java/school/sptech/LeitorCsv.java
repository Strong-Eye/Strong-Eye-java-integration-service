package school.sptech;

import school.sptech.entity.Leitura;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class LeitorCsv {

    public static List<Leitura> lerLeituras(BufferedReader leitor) throws IOException {
        List<Leitura> leituras = new ArrayList<>();

        // pula o cabeçalho
        leitor.readLine();

        String linha;
        while ((linha = leitor.readLine()) != null) {
            // CSV usa ponto-e-vírgula como separador nas linhas do S3
            String[] colunas = linha.split(";", -1);

            if (linha.isBlank() || colunas.length < 9) {
                Mensagem.mostrar("AVISO - Linha ignorada (formato inválido): " + linha);
                continue;
            }

            try {
                // Os arquivos têm várias colunas; os últimos campos (como top_processos) podem conter separadores.
                // Mapear os primeiros 9 campos fixos e juntar o restante em top_processos se existir.
                String maquina = colunas[0].trim();
                String uuid = colunas[1].trim();
                Double cpu = paraDecimal(colunas[2]);
                Double ram = paraDecimal(colunas[3]);
                Double disco = paraDecimal(colunas[4]);
                // parse bytes and interval with normalization
                Double bytesInicio = parseNumeroSeguro(colunas[5]);
                Double bytesFim = parseNumeroSeguro(colunas[6]);
                Double intervalo = parseNumeroSeguro(colunas[7]);
                Integer totalProcessos = paraInteiro(colunas[8]);
                // juntar o restante como top_processos
                StringBuilder top = new StringBuilder();
                if (colunas.length > 9) {
                    for (int i = 9; i < colunas.length - 1; i++) {
                        if (top.length() > 0) top.append(';');
                        top.append(colunas[i]);
                    }
                }
                // último campo expected to be data_hora
                String dataHora = colunas[colunas.length - 1].trim();

                // calcular rede em Mbps a partir dos bytes e do intervalo
                Double redeMbps = null;
                try {
                    if (bytesInicio != null && bytesFim != null && intervalo != null) {
                        double delta = bytesFim - bytesInicio;
                        // validações básicas
                        if (delta < 0) {
                            Mensagem.mostrar("AVISO - Leitura " + uuid + " em " + dataHora + " -> contador reiniciado (delta<0)");
                        } else if (intervalo <= 0.0) {
                            Mensagem.mostrar("AVISO - Leitura " + uuid + " em " + dataHora + " -> intervalo inválido: " + intervalo);
                        } else {
                            double bytesPorSegundo = delta / intervalo;
                            double mbps = (bytesPorSegundo * 8.0) / 1_000_000.0;
                            // limites sensatos: rejeitar valores absurdos
                            final double MAX_MBPS = 12000.0; // 12 Gbps
                            final double MAX_BYTES_PER_SEC = 1.5e9; // ~1.5 billion bytes/s
                            if (bytesPorSegundo > MAX_BYTES_PER_SEC || mbps > MAX_MBPS) {
                                Mensagem.mostrar("AVISO - Leitura " + uuid + " em " + dataHora + " -> valor fora do limite: mbps=" + mbps + " bytes/s=" + bytesPorSegundo);
                                // logar raw data para análise
                                try {
                                    java.nio.file.Path logsDir = java.nio.file.Paths.get("logs");
                                    if (!java.nio.file.Files.exists(logsDir)) java.nio.file.Files.createDirectories(logsDir);
                                    java.nio.file.Path p = logsDir.resolve("problematic-readings.log");
                                    String row = String.format("%s | uuid=%s | data=%s | bytesInicio=%s | bytesFim=%s | intervalo=%s | delta=%s | bytes/s=%.3f | mbps=%.3f\n",
                                            java.time.OffsetDateTime.now(), uuid, dataHora, bytesInicio, bytesFim, intervalo, delta, bytesPorSegundo, mbps);
                                    java.nio.file.Files.writeString(p, row, java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.APPEND);
                                } catch (Exception ignore) {}
                            } else {
                                redeMbps = Math.round(mbps * 1000.0) / 1000.0; // 3 casas
                            }
                        }
                    }
                } catch (Exception ex) {
                    Mensagem.mostrar("AVISO - erro calculando rede para leitura " + uuid + ": " + ex.getMessage());
                }

                Leitura leituraObj = new Leitura(
                        maquina,
                        uuid,
                        cpu,
                        ram,
                        disco,
                        bytesFim,
                        totalProcessos,
                        dataHora
                );
                leituraObj.setRedeMbps(redeMbps);
                // log apenas quando leitura está fora do padrão (inválida ou mbps absurdo)
                if (redeMbps == null) {
                    Mensagem.mostrar(String.format("AVISO - Leitura %s em %s -> rede_mbps inválido (bytesInicio=%s bytesFim=%s intervalo=%s)", uuid, dataHora, bytesInicio, bytesFim, intervalo));
                } else {
                    // caso o valor calculado seja maior que o limite sensato, logamos como aviso
                    final double MAX_MBPS = 10000.0;
                    if (redeMbps > MAX_MBPS) {
                        Mensagem.mostrar(String.format("AVISO - Leitura %s em %s -> mbps absurdo calculado=%.3f (bytesInicio=%s bytesFim=%s intervalo=%s)", uuid, dataHora, redeMbps, bytesInicio, bytesFim, intervalo));
                        // não aceitar esse valor: marcar como inválido
                        leituraObj.setRedeMbps(null);
                    }
                }
                leituras.add(leituraObj);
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

    private static Double parseNumeroSeguro(String texto) {
        if (texto == null) return null;
        String s = texto.trim();
        if (s.isEmpty()) return null;
        // remover aspas
        if ((s.startsWith("\"") && s.endsWith("\"")) || (s.startsWith("'") && s.endsWith("'"))) {
            s = s.substring(1, s.length() - 1);
        }
        // remover separadores de milhar comuns
        s = s.replaceAll("\\s+", "");
        s = s.replaceAll(",", "");
        // agora tentar parse com ponto como decimal
        try {
            return Double.parseDouble(s);
        } catch (Exception e) {
            try {
                // tentar substituir vírgula por ponto
                // remover espaço comum e NBSP (\u00A0), depois trocar vírgula por ponto
                String alt = s.replace("\u00A0", "")
                        .replace(" ", "")
                        .replace(',', '.');
                return Double.parseDouble(alt);
            } catch (Exception ex) {
                return null;
            }
        }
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
