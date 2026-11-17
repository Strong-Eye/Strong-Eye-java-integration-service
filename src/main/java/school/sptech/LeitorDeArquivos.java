package school.sptech;

import entities.Leitura;

import java.util.List;

public interface LeitorDeArquivos {

    List<String> listarArquivosCsv();

    List<Leitura> lerArquivo(String nomeArquivo);
}
