package school.sptech.provider;

import school.sptech.Configuracao;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import school.sptech.exception.ConfiguracaoInvalidaException;

public class S3Provider {

    public S3Client getS3Client() {
        String regionName;
        try {
            regionName = Configuracao.buscar("AWS_REGION");
        } catch (ConfiguracaoInvalidaException e) {
            regionName = "us-east-1"; // fallback
        }

        Region region = Region.of(regionName);

        // se houver credenciais explícitas no .env/configuração, use-as; caso contrário use DefaultCredentialsProvider
        try {
            String accessKey = Configuracao.buscar("AWS_ACCESS_KEY_ID");
            String secretKey = Configuracao.buscar("AWS_SECRET_ACCESS_KEY");
            String sessionToken = Configuracao.buscar("AWS_SESSION_TOKEN", null);

            if (accessKey != null && !accessKey.isBlank() && secretKey != null && !secretKey.isBlank()) {
                software.amazon.awssdk.auth.credentials.AwsCredentialsProvider provider;
                if (sessionToken == null || sessionToken.isBlank()) {
                    provider = software.amazon.awssdk.auth.credentials.StaticCredentialsProvider.create(
                            software.amazon.awssdk.auth.credentials.AwsBasicCredentials.create(accessKey, secretKey)
                    );
                } else {
                    provider = software.amazon.awssdk.auth.credentials.StaticCredentialsProvider.create(
                            software.amazon.awssdk.auth.credentials.AwsSessionCredentials.create(accessKey, secretKey, sessionToken)
                    );
                }

                return S3Client.builder()
                        .region(region)
                        .credentialsProvider(provider)
                        .build();
            }
        } catch (Exception ignored) {
            // se falhar, cai para DefaultCredentialsProvider
        }

        return S3Client.builder()
                .region(region)
                .credentialsProvider(DefaultCredentialsProvider.create())
                .build();
    }
}
