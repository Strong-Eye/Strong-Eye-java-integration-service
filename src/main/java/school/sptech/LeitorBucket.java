package school.sptech;

import school.sptech.entity.Leitura;
import software.amazon.awssdk.core.sync.ResponseTransformer;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.ListObjectsRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;
import software.amazon.awssdk.services.s3.model.S3Object;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class LeitorBucket implements LeitorDeArquivos {

    private final S3Client s3Client;
    private final String nomeBucket;
    private final String prefixo;

    public LeitorBucket(S3Client s3Client, String nomeBucket, String prefixo) {
        this.s3Client = s3Client;
        this.nomeBucket = nomeBucket;
        this.prefixo = prefixo;
    }

    @Override
    public List<String> listarArquivosCsv() {
        List<String> arquivos = new ArrayList<>();

        ListObjectsRequest requisicao = ListObjectsRequest.builder()
                .bucket(nomeBucket)
                .prefix(prefixo)
                .build();

        try {
            for (S3Object objeto : s3Client.listObjects(requisicao).contents()) {
                if (objeto.key().endsWith(".csv")) {
                    arquivos.add(objeto.key());
                }
            }
        } catch (S3Exception e) {
            Mensagem.mostrar("ERRO - Não foi possível listar o bucket " + nomeBucket + ": " + e.getMessage());
        }

        return arquivos;
    }

    @Override
    public List<Leitura> lerArquivo(String nomeArquivo) {
        GetObjectRequest requisicao = GetObjectRequest.builder()
                .bucket(nomeBucket)
                .key(nomeArquivo)
                .build();

        try (InputStream arquivo = s3Client.getObject(requisicao, ResponseTransformer.toInputStream());
             BufferedReader leitor = new BufferedReader(new InputStreamReader(arquivo, StandardCharsets.UTF_8))) {
            return LeitorCsv.lerLeituras(leitor);
        } catch (IOException | S3Exception e) {
            Mensagem.mostrar("ERRO - Não foi possível ler o arquivo " + nomeArquivo + ": " + e.getMessage());
            return new ArrayList<>();
        }
    }
}
