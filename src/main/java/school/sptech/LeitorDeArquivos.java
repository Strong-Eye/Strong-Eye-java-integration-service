package school.sptech;

import school.sptech.entity.Leitura;

import java.util.List;

public interface LeitorDeArquivos {

    List<String> listarArquivosCsv();

    List<Leitura> lerArquivo(String nomeArquivo);
}
