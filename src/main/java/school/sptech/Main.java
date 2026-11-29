package school.sptech;

import school.sptech.dao.*;
import school.sptech.entity.Leitura;
import org.springframework.dao.DataAccessException;
import school.sptech.exception.ConfiguracaoInvalidaException;
import school.sptech.provider.JiraServiceProvider;
import school.sptech.provider.S3Provider;
import school.sptech.service.EmailAlertaService;
import school.sptech.service.JiraConsultaService;

import java.util.List;
import java.util.Locale;

public class Main {

    public static void main(String[] args) {
        executar();
    }

    public static void executar() {
        Locale.setDefault(Locale.US);
        Mensagem.mostrarDigitando("INFO - Iniciando o Strong Eye em: " + Mensagem.dataHoraAtual());

        try {
            ConexaoBanco conexao = new ConexaoBanco(false);
            RadarDao radarDao = new RadarDao(conexao.getJdbcTemplate());
            LeitorDeArquivos leitor = criarLeitor();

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
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        Mensagem.mostrar("Processo finalizado em: " + Mensagem.dataHoraAtual());
        Mensagem.mostrar("Muito Obrigado por usar o Sistema Strong Eye");
    }

    private static LeitorDeArquivos criarLeitor() {
        String nomeBucket = Configuracao.buscar("BUCKET_NAME");
        String prefixo = Configuracao.buscar("BUCKET_PREFIXO", "gold/");
        Mensagem.mostrar("INFO - Buscando arquivos em s3://" + nomeBucket + "/" + prefixo);
        return new LeitorBucket(new S3Provider().getS3Client(), nomeBucket, prefixo);
    }

    private static void processarArquivos(List<String> arquivos, LeitorDeArquivos leitor, RadarDao radarDao) throws InterruptedException {
        ConexaoBanco conexao = new ConexaoBanco(false);
        UsuarioDao usuarioDao = new UsuarioDao(conexao.getJdbcTemplate());
        AlertaDao alertaDao = new AlertaDao(conexao.getJdbcTemplate());
        ChamadoDao chamadoDao = new ChamadoDao(conexao.getJdbcTemplate());
        LeituraDao leituraDao = new LeituraDao(conexao.getJdbcTemplate());
        EmailAlertaService emailService = new EmailAlertaService(
                Configuracao.buscar("SMTP_HOST"),
                Integer.parseInt(Configuracao.buscar("SMTP_PORT", "587")),
                Configuracao.buscar("SMTP_USER"),
                Configuracao.buscar("SMTP_PASS")
        );
            IntegracaoJiraDao integracaoJiraDao = new IntegracaoJiraDao(conexao.getJdbcTemplate());
            JiraServiceProvider jiraProvider = new JiraServiceProvider(integracaoJiraDao);
            Verificador verificador = new Verificador(radarDao, usuarioDao, alertaDao, chamadoDao, leituraDao, emailService, jiraProvider);

            int ingestMinutes = Integer.parseInt(Configuracao.buscar("INGEST_INTERVAL_MINUTES", "60"));
            int syncMinutes = Integer.parseInt(Configuracao.buscar("SYNC_INTERVAL_MINUTES", "30"));

            java.util.concurrent.ScheduledExecutorService scheduler = java.util.concurrent.Executors.newScheduledThreadPool(2);

            Runnable ingestTask = () -> {
                try {
                    Mensagem.mostrar("INFO - Iniciando job de ingestao");
                    int totalLeituras = 0;
                    List<String> arquivosJob = leitor.listarArquivosCsv();
                    for (String arquivo : arquivosJob) {
                        Mensagem.mostrar("INFO - Lendo arquivo: " + arquivo);
                        List<Leitura> leituras = leitor.lerArquivo(arquivo);
                        totalLeituras += leituras.size();
                        verificador.verificarLeituras(leituras);
                    }
                    Mensagem.mostrar(String.format("INFO - Job ingestao finalizado: arquivos=%d, leituras=%d, eventos=%d",
                            arquivosJob.size(), totalLeituras, verificador.getTotalDeAlertas()));
                } catch (Exception e) {
                    Mensagem.mostrar("ERRO no job de ingestao: " + e.getMessage());
                }
            };

            Runnable syncTask = () -> {
                try {
                    Mensagem.mostrar("INFO - Iniciando job de sincronizacao com Jira");
                    java.util.List<Integer> empresas = integracaoJiraDao.listarEmpresasIntegradas();
                    int totalAtualizados = 0;
                    for (Integer idEmpresa : empresas) {
                        try {
                            JiraConsultaService consulta = jiraProvider.getConsultaService(idEmpresa, Configuracao.buscar("JIRA_SYNC_JQL", ""), chamadoDao, radarDao);
                            if (consulta == null) {
                                Mensagem.mostrar("AVISO - sem JiraConsultaService para empresa " + idEmpresa);
                                continue;
                            }
                            int atualizados = consulta.sincronizarChamados();
                            totalAtualizados += atualizados;
                            Mensagem.mostrar("INFO - Empresa " + idEmpresa + " sincronizados: " + atualizados);
                        } catch (Exception e) {
                            Mensagem.mostrar("ERRO ao sincronizar empresa " + idEmpresa + ": " + e.getMessage());
                        }
                    }
                    Mensagem.mostrar("INFO - Job sincronizacao finalizado. totalAtualizados=" + totalAtualizados);
                } catch (Exception e) {
                    Mensagem.mostrar("ERRO no job de sincronizacao: " + e.getMessage());
                }
            };

            java.util.concurrent.atomic.AtomicBoolean ingestRunning = new java.util.concurrent.atomic.AtomicBoolean(false);
            java.util.concurrent.atomic.AtomicBoolean syncRunning = new java.util.concurrent.atomic.AtomicBoolean(false);

            // função que agenda recursivamente usando schedule (não permite overlap)
            java.util.function.BiConsumer<Runnable, Integer> scheduleRec = new java.util.function.BiConsumer<Runnable, Integer>() {
                @Override
                public void accept(Runnable task, Integer minutes) {
                    scheduler.schedule(() -> {
                        try {
                            task.run();
                        } finally {
                            // reagenda
                            this.accept(task, minutes);
                        }
                    }, minutes, java.util.concurrent.TimeUnit.MINUTES);
                }
            };


            Runnable ingestWrapper = () -> {
                if (!ingestRunning.compareAndSet(false, true)) {
                    Mensagem.mostrar("AVISO - job de ingestao ja em execucao, pulando esta vez");
                    return;
                }
                try { ingestTask.run(); } finally { ingestRunning.set(false); }
            };

            Runnable syncWrapper = () -> {
                if (!syncRunning.compareAndSet(false, true)) {
                    Mensagem.mostrar("AVISO - job de sincronizacao ja em execucao, pulando esta vez");
                    return;
                }
                try { syncTask.run(); } finally { syncRunning.set(false); }
            };

            // agendar a primeira execucao imediata (delay 0)
            scheduler.schedule(ingestWrapper, 0, java.util.concurrent.TimeUnit.MINUTES);
            scheduler.schedule(syncWrapper, 0, java.util.concurrent.TimeUnit.MINUTES);

            // e reagendar recursivamente
            scheduleRec.accept(ingestWrapper, ingestMinutes);
            scheduleRec.accept(syncWrapper, syncMinutes);

            Mensagem.mostrar("INFO - Scheduler iniciado: ingest=" + ingestMinutes + "m, sync=" + syncMinutes + "m");
            Thread.currentThread().join();
    }
}
