package school.sptech;

import school.sptech.entity.Leitura;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class LeitorPastaLocal implements LeitorDeArquivos {

    private final File pasta;

    public LeitorPastaLocal(String caminhoPasta) {
        this.pasta = new File(caminhoPasta);
    }

    @Override
    public List<String> listarArquivosCsv() {
        List<String> arquivos = new ArrayList<>();
        File[] conteudoDaPasta = pasta.listFiles();

        if (conteudoDaPasta == null) {
            Mensagem.mostrar("ERRO - Pasta não encontrada: " + pasta.getAbsolutePath());
            return arquivos;
        }

        for (File arquivo : conteudoDaPasta) {
            if (arquivo.isFile() && arquivo.getName().endsWith(".csv")) {
                arquivos.add(arquivo.getPath());
            }
        }

        return arquivos;
    }

    @Override
    public List<Leitura> lerArquivo(String nomeArquivo) {
        try (BufferedReader leitor = new BufferedReader(
                new InputStreamReader(new FileInputStream(nomeArquivo), StandardCharsets.UTF_8))) {
            return LeitorCsv.lerLeituras(leitor);
        } catch (IOException e) {
            Mensagem.mostrar("ERRO - Não foi possível ler o arquivo " + nomeArquivo + ": " + e.getMessage());
            return new ArrayList<>();
        }
    }
}
