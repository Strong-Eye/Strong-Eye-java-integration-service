package school.sptech;

import school.sptech.dao.AlertaDao;
import school.sptech.dao.ChamadoDao;
import school.sptech.dao.LeituraDao;
import school.sptech.dao.RadarDao;
import school.sptech.dao.UsuarioDao;
import school.sptech.entity.Chamado;
import school.sptech.entity.Leitura;
import school.sptech.entity.LeituraBD;
import school.sptech.entity.Parametro;
import school.sptech.entity.Radar;
import school.sptech.entity.Usuario;
import school.sptech.enums.Prioridade;
import school.sptech.enums.StatusChamado;
import school.sptech.enums.TipoAlerta;
import school.sptech.exception.ConfiguracaoInvalidaException;
import school.sptech.provider.JiraServiceProvider;
import school.sptech.service.EmailAlertaService;
import school.sptech.service.JiraChamadoService;
import school.sptech.service.JiraIssueResult;

import java.sql.Timestamp;
import java.time.DateTimeException;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class Verificador {

    private static final long CARENCIA_ALERTA_MINUTOS = 30;

    private static final double MARGEM_PRIORIDADE_ALTA = 5.0;

    private static final DateTimeFormatter FORMATO_ISO_LOCAL = new DateTimeFormatterBuilder()
            .append(DateTimeFormatter.ISO_LOCAL_DATE)
            .optionalStart().appendLiteral('T').optionalEnd()
            .optionalStart().appendLiteral(' ').optionalEnd()
            .append(DateTimeFormatter.ISO_LOCAL_TIME)
            .toFormatter();

    private static final DateTimeFormatter FORMATO_BR = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private final RadarDao radarDao;
    private final UsuarioDao usuarioDao;
    private final AlertaDao alertaDao;
    private final ChamadoDao chamadoDao;
    private final LeituraDao leituraDao;
    private final EmailAlertaService emailAlertaService;
    private final JiraServiceProvider jiraProvider;

    private final ZoneId fusoCsv;

    private int totalAlertas = 0;
    private int totalChamados = 0;

    public Verificador(RadarDao radarDao, UsuarioDao usuarioDao, AlertaDao alertaDao, ChamadoDao chamadoDao,
                       LeituraDao leituraDao, EmailAlertaService emailAlertaService,
                       JiraServiceProvider jiraProvider) {
        this.radarDao = radarDao;
        this.usuarioDao = usuarioDao;
        this.alertaDao = alertaDao;
        this.chamadoDao = chamadoDao;
        this.leituraDao = leituraDao;
        this.emailAlertaService = emailAlertaService;
        this.jiraProvider = jiraProvider;
        this.fusoCsv = lerFusoCsv();
    }

    public void verificarLeituras(List<Leitura> leituras) {
        List<LeituraDatada> validas = new ArrayList<>();
        int ignoradas = 0;

        for (Leitura leitura : leituras) {
            Timestamp instante = leitura.getUuid() == null ? null : converterDataHora(leitura.getDataHora());
            if (instante == null) {
                ignoradas++;
                continue;
            }
            validas.add(new LeituraDatada(leitura, instante));
        }

        if (ignoradas > 0) {
            Mensagem.mostrar("AVISO - " + ignoradas + " leitura(s) ignorada(s): sem uuid ou com data_hora inválida");
        }

        validas.sort(Comparator
                .comparing((LeituraDatada l) -> l.leitura.getUuid().trim())
                .thenComparing(l -> l.instante));

        int inicio = 0;
        while (inicio < validas.size()) {
            String uuid = validas.get(inicio).leitura.getUuid().trim();
            int fim = inicio;
            while (fim < validas.size() && validas.get(fim).leitura.getUuid().trim().equals(uuid)) {
                fim++;
            }
            processarRadar(uuid, validas.subList(inicio, fim));
            inicio = fim;
        }
    }

    public int getTotalDeAlertas() {
        return totalAlertas + totalChamados;
    }

    public int getTotalAlertasGravados() {
        return totalAlertas;
    }

    public int getTotalChamadosAbertos() {
        return totalChamados;
    }

    private void processarRadar(String uuid, List<LeituraDatada> leituras) {
        try {
            Radar radar = radarDao.buscarPorUuid(uuid);
            if (radar == null) {
                Mensagem.mostrar("AVISO - radar com UUID " + uuid + " não cadastrado, leituras ignoradas");
                return;
            }
            if (radar.getStatus() == null || radar.getStatus() != 1) {
                return;
            }

            List<EstadoComponente> estados = carregarEstados(radar);

            for (LeituraDatada leitura : leituras) {
                for (EstadoComponente estado : estados) {
                    processarLeitura(radar, estado, leitura);
                }
            }

            salvarUltimasLeituras(radar, estados);

        } catch (Exception e) {
            Mensagem.mostrar("ERRO - falha ao processar o radar " + uuid + ": " + e.getMessage());
        }
    }

    private List<EstadoComponente> carregarEstados(Radar radar) {
        List<Parametro> parametros = radarDao.buscarParametros(radar.getId());
        List<LeituraBD> marcas = leituraDao.buscarPorRadar(radar.getId());

        List<EstadoComponente> estados = new ArrayList<>();
        for (Parametro parametro : parametros) {
            EstadoComponente estado = new EstadoComponente(parametro);
            for (LeituraBD marca : marcas) {
                if (Objects.equals(marca.getFkComponente(), parametro.getFkComponente())) {
                    estado.marcaDagua = marca.getDataLeitura();
                }
            }
            estados.add(estado);
        }
        return estados;
    }

    private void processarLeitura(Radar radar, EstadoComponente estado, LeituraDatada leitura) {
        Double valor = leitura.leitura.getValorPorComponente(estado.parametro.getNome());
        if (valor == null) {
            return;
        }

        if (estado.marcaDagua != null && !leitura.instante.after(estado.marcaDagua)) {
            return;
        }

        estado.marcaDagua = leitura.instante;
        estado.ultimoValor = valor;

        avaliar(radar, estado, valor, leitura);
    }

    private void avaliar(Radar radar, EstadoComponente estado, Double valor, LeituraDatada leitura) {
        Parametro parametro = estado.parametro;
        boolean passouAlerta = atingiu(valor, parametro.getValorAlerta());
        boolean passouChamado = atingiu(valor, parametro.getValorChamado());

        if (!passouAlerta && !passouChamado) {
            estado.inicioProblema = null;
            return;
        }

        if (estado.inicioProblema == null) {
            estado.inicioProblema = leitura.instante;
        }

        boolean alertaNovo = registrarAlerta(radar, estado, valor, leitura.instante);
        Chamado chamadoNovo = passouChamado ? abrirChamadoSeNecessario(radar, estado, valor, leitura) : null;

        if (chamadoNovo != null) {
            notificarGestores(radar.getFkEmpresa(),
                    parametro.getNome() + " (chamado " + chamadoNovo.getJiraKey() + ")",
                    valor, parametro.getValorChamado());
        } else if (alertaNovo && chamadoAbertoDe(radar, estado) == null) {
            notificarGestores(radar.getFkEmpresa(), parametro.getNome(), valor, parametro.getValorAlerta());
        }
    }

    private boolean registrarAlerta(Radar radar, EstadoComponente estado, Double valor, Timestamp instante) {
        Parametro parametro = estado.parametro;

        if (!estado.ultimoAlertaCarregado) {
            estado.ultimoAlerta = alertaDao.buscarUltimoAlerta(radar.getId(), parametro.getFkComponente());
            estado.ultimoAlertaCarregado = true;
        }

        if (estado.ultimoAlerta != null && !passouCarencia(estado.ultimoAlerta, instante)) {
            return false;
        }

        Long idAlerta = alertaDao.inserir(radar.getId(), parametro.getFkComponente(),
                TipoAlerta.LIMITE.getValor(), valor, parametro.getValorAlerta(), instante);

        if (idAlerta == null) {
            return false;
        }

        estado.ultimoAlerta = instante;
        totalAlertas++;
        return true;
    }

    private Chamado abrirChamadoSeNecessario(Radar radar, EstadoComponente estado, Double valor, LeituraDatada leitura) {
        Parametro parametro = estado.parametro;

        if (chamadoAbertoDe(radar, estado) != null || estado.criacaoFalhou) {
            return null;
        }

        JiraIssueResult issue = criarIssueNoJira(radar, parametro, valor, leitura.leitura.getDataHora());
        if (issue == null) {
            estado.criacaoFalhou = true;
            return null;
        }
        if (issue.getKey() == null || issue.getId() == null) {
            Mensagem.mostrar("ERRO - o Jira criou o chamado, mas não devolveu chave ou id (key=" + issue.getKey()
                    + ", id=" + issue.getId() + "); não foi possível gravar no banco");
            estado.criacaoFalhou = true;
            return null;
        }

        Timestamp inicioProblema = estado.inicioProblema != null ? estado.inicioProblema : leitura.instante;
        if (estado.ultimoAlerta != null && estado.ultimoAlerta.before(inicioProblema)
                && !passouCarencia(estado.ultimoAlerta, inicioProblema)) {
            inicioProblema = estado.ultimoAlerta;
        }

        Chamado chamado = new Chamado();
        chamado.setJiraKey(issue.getKey());
        chamado.setJiraId(issue.getId());
        chamado.setFkRadar(radar.getId());
        chamado.setFkComponente(parametro.getFkComponente());
        chamado.setPrioridade(definirPrioridade(valor, parametro).getCodigo());
        chamado.setStatus(StatusChamado.ABERTO.getCodigo());
        chamado.setStatusJira(null);
        chamado.setValorMedido(valor);
        chamado.setValorChamado(parametro.getValorChamado());
        chamado.setDataInicioProblema(inicioProblema);
        chamado.setDataCriacao(new Timestamp(System.currentTimeMillis()));

        estado.chamadoAberto = chamado;

        try {
            Long idChamado = chamadoDao.inserir(chamado);
            chamado.setId(idChamado.intValue());
            int vinculados = chamadoDao.vincularAlertas(chamado.getId(), radar.getId(),
                    parametro.getFkComponente(), inicioProblema);
            totalChamados++;
            Mensagem.mostrar("INFO - Chamado " + chamado.getJiraKey() + " gravado (id=" + idChamado + "), "
                    + vinculados + " alerta(s) vinculado(s)");
        } catch (Exception e) {
            Mensagem.mostrar("ERRO - chamado " + issue.getKey() + " criado no Jira, mas não gravado no banco: "
                    + e.getMessage() + ". Confira o Jira para não abrir um chamado duplicado.");
        }

        return chamado;
    }

    private Chamado chamadoAbertoDe(Radar radar, EstadoComponente estado) {
        if (!estado.chamadoCarregado) {
            estado.chamadoAberto = chamadoDao.buscarAberto(radar.getId(), estado.parametro.getFkComponente());
            estado.chamadoCarregado = true;
        }
        return estado.chamadoAberto;
    }

    private JiraIssueResult criarIssueNoJira(Radar radar, Parametro parametro, Double valor, String dataHora) {
        try {
            JiraChamadoService jira = jiraProvider.getChamadoService(radar.getFkEmpresa());
            if (jira == null) {
                Mensagem.mostrar("AVISO - sem configuração do Jira para a empresa " + radar.getFkEmpresa()
                        + ", chamado não criado");
                return null;
            }

            String resumo = String.format(Locale.US, "%s - %s em %.2f (limite %.2f)",
                    radar.getNome(), parametro.getNome().toUpperCase(), valor, parametro.getValorChamado());

            String descricao = String.format(Locale.US,
                    "Radar: %s (modelo %s). UUID: %s. Componente: %s. "
                            + "Valor medido: %.2f (limite do chamado: %.2f). Leitura registrada em: %s.",
                    radar.getNome(), radar.getModelo(), radar.getUuid(), parametro.getNome(),
                    valor, parametro.getValorChamado(), dataHora);

            return jira.criarSolicitacao(resumo, descricao);

        } catch (ConfiguracaoInvalidaException e) {
            Mensagem.mostrar("AVISO - chamado não aberto no Jira: " + e.getMessage());
        } catch (Exception e) {
            Mensagem.mostrar("ERRO - falha ao criar chamado no Jira para a empresa "
                    + radar.getFkEmpresa() + ": " + e.getMessage());
        }
        return null;
    }

    private Prioridade definirPrioridade(Double valor, Parametro parametro) {
        if (valor >= parametro.getValorChamado() + MARGEM_PRIORIDADE_ALTA) {
            return Prioridade.ALTA;
        }
        return Prioridade.MEDIA;
    }

    private void salvarUltimasLeituras(Radar radar, List<EstadoComponente> estados) {
        for (EstadoComponente estado : estados) {
            if (estado.ultimoValor != null) {
                leituraDao.salvarUltimaLeitura(radar.getId(), estado.parametro.getFkComponente(),
                        estado.ultimoValor, estado.marcaDagua);
            }
        }
    }

    private void notificarGestores(Integer idEmpresa, String descricaoParametro, Double valorAtual, Double limite) {
        if (idEmpresa == null || valorAtual == null || limite == null) {
            return;
        }
        try {
            List<Usuario> gestores = usuarioDao.listarGestores(idEmpresa);
            for (Usuario gestor : gestores) {
                try {
                    emailAlertaService.enviarAlerta(gestor.getEmail(), gestor.getNome(),
                            descricaoParametro, valorAtual, limite);
                } catch (Exception e) {
                    Mensagem.mostrar("ERRO - falha ao enviar e-mail para " + gestor.getEmail() + ": " + e.getMessage());
                }
            }
        } catch (Exception e) {
            Mensagem.mostrar("AVISO - falha ao obter os gestores da empresa " + idEmpresa + ": " + e.getMessage());
        }
    }

    private static boolean atingiu(Double valor, Double limite) {
        return valor != null && limite != null && valor >= limite;
    }

    private static boolean passouCarencia(Timestamp ultimoAlerta, Timestamp atual) {
        return Duration.between(ultimoAlerta.toInstant(), atual.toInstant()).toMinutes() >= CARENCIA_ALERTA_MINUTOS;
    }

    private Timestamp converterDataHora(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        String t = texto.trim();

        try {
            return paraTimestamp(OffsetDateTime.parse(t).toInstant());
        } catch (DateTimeParseException ignorada) {
            // segue para os formatos sem fuso
        }
        try {
            return paraTimestamp(LocalDateTime.parse(t, FORMATO_ISO_LOCAL).atZone(fusoCsv).toInstant());
        } catch (DateTimeParseException ignorada) {
            // segue
        }
        try {
            return paraTimestamp(LocalDateTime.parse(t, FORMATO_BR).atZone(fusoCsv).toInstant());
        } catch (DateTimeParseException ignorada) {
            return null;
        }
    }

    private static Timestamp paraTimestamp(Instant instante) {
        return Timestamp.from(instante.truncatedTo(ChronoUnit.SECONDS));
    }

    private static ZoneId lerFusoCsv() {
        String nome = Configuracao.buscar("CSV_FUSO", "UTC");
        try {
            return ZoneId.of(nome);
        } catch (DateTimeException e) {
            Mensagem.mostrar("AVISO - CSV_FUSO inválido (" + nome + "), usando UTC");
            return ZoneOffset.UTC;
        }
    }

    private static class LeituraDatada {
        final Leitura leitura;
        final Timestamp instante;

        LeituraDatada(Leitura leitura, Timestamp instante) {
            this.leitura = leitura;
            this.instante = instante;
        }
    }

    private static class EstadoComponente {
        final Parametro parametro;

        Timestamp marcaDagua;
        Double ultimoValor;

        Timestamp ultimoAlerta;
        boolean ultimoAlertaCarregado;

        Chamado chamadoAberto;
        boolean chamadoCarregado;
        boolean criacaoFalhou;

        Timestamp inicioProblema;

        EstadoComponente(Parametro parametro) {
            this.parametro = parametro;
        }
    }
}