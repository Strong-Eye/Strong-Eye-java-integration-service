package school.sptech;

import school.sptech.entity.Leitura;
import org.springframework.dao.DataAccessException;
import school.sptech.dao.RadarDao;
import school.sptech.exception.ConfiguracaoInvalidaException;

import java.util.List;
import java.util.Locale;

public class Main {

    public static void main(String[] args) {
        executar(false);
    }

    public static void executar(boolean modoLocal) {
        Locale.setDefault(Locale.US);
        Mensagem.mostrarDigitando("INFO - Iniciando o Strong Eye em: " + Mensagem.dataHoraAtual());

        try {
            ConexaoBanco conexao = new ConexaoBanco(modoLocal);
            RadarDao radarDao = new RadarDao(conexao.getJdbcTemplate());
            LeitorDeArquivos leitor = criarLeitor(modoLocal);

            List<String> arquivos = leitor.listarArquivosCsv();

            if (arquivos.isEmpty()) {
                Mensagem.mostrar("AVISO - Nenhum arquivo .csv encontrado");
            } else {
                processarArquivos(arquivos, leitor, radarDao);
            }

        } catch (ConfiguracaoInvalidaException e) {
            Mensagem.mostrar("ERRO - Configuração inválida: " + e.getMessage());
        } catch (DataAccessException e) {
            Mensagem.mostrar("ERRO - Falha ao acessar o banco de dados: " + e.getMessage());
        }

        Mensagem.mostrar("Processo finalizado em: " + Mensagem.dataHoraAtual());
        Mensagem.mostrar("Muito Obrigado por usar o Sistema Strong Eye");
    }

    private static LeitorDeArquivos criarLeitor(boolean modoLocal) {
        if (modoLocal) {
            String pasta = Configuracao.buscar("PASTA_LOCAL", "dados-teste");
            Mensagem.mostrar("INFO - MODO LOCAL: banco H2 em memória e arquivos da pasta " + pasta);
            return new LeitorPastaLocal(pasta);
        }

        String nomeBucket = Configuracao.buscar("BUCKET_NAME");
        String prefixo = Configuracao.buscar("BUCKET_PREFIXO", "gold/");
        Mensagem.mostrar("INFO - Buscando arquivos em s3://" + nomeBucket + "/" + prefixo);
        return new LeitorBucket(new S3Provider().getS3Client(), nomeBucket, prefixo);
    }

    private static void processarArquivos(List<String> arquivos, LeitorDeArquivos leitor, RadarDao radarDao) {
        VerificadorDeAlertas verificador = new VerificadorDeAlertas(radarDao);
        int totalDeLeituras = 0;

        for (String arquivo : arquivos) {
            Mensagem.separador();
            Mensagem.mostrar("INFO - Lendo arquivo: " + arquivo);

            List<Leitura> leituras = leitor.lerArquivo(arquivo);
            totalDeLeituras += leituras.size();

            verificador.verificarLeituras(leituras);
        }

        Mensagem.separador();
        Mensagem.mostrar(String.format("INFO - Arquivos lidos: %d | Leituras: %d | Alertas: %d",
                arquivos.size(), totalDeLeituras, verificador.getTotalDeAlertas()));
    }
}
