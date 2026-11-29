package school.sptech.service;

import school.sptech.Mensagem;
import school.sptech.dao.ChamadoDao;
import school.sptech.dao.RadarDao;
import school.sptech.entity.Componente;
import school.sptech.entity.Radar;
import school.sptech.enums.Prioridade;
import school.sptech.enums.StatusChamado;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.text.Normalizer;
import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class JiraConsultaService {

    private static final Pattern UUID_PATTERN = Pattern.compile(
            "(?i)\\b[0-9a-f]{8}-(?:[0-9a-f]{4}-){3}[0-9a-f]{12}\\b"
    );

    private static final Pattern COMPONENT_PATTERN = Pattern.compile(
            "(?i)\\bcomponente\\s*:?\\s*([\\p{L}\\p{N}_-]+)"
    );

    private final String baseUrl;
    private final String email;
    private final String apiToken;
    private final String jql;

    private final HttpClient httpClient;
    private final ChamadoDao chamadoDao;
    private final RadarDao radarDao;

    public JiraConsultaService(
            String baseUrl,
            String email,
            String apiToken,
            String jql,
            ChamadoDao chamadoDao,
            RadarDao radarDao
    ) {
        this.baseUrl = baseUrl.replaceAll("/+$", "");
        this.email = email;
        this.apiToken = apiToken;
        this.jql = jql;
        this.chamadoDao = chamadoDao;
        this.radarDao = radarDao;
        this.httpClient = HttpClient.newHttpClient();
    }

    private String gerarAutenticacao() {
        String credenciais = email + ":" + apiToken;

        return "Basic " + Base64.getEncoder().encodeToString(
                credenciais.getBytes(StandardCharsets.UTF_8)
        );
    }

    private HttpResponse<String> executarGet(String url) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Authorization", gerarAutenticacao())
                .header("Accept", "application/json")
                .GET()
                .build();

        return httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );
    }

    private String extrairTexto(Object node) {
        if (node == null || node == JSONObject.NULL) {
            return "";
        }

        if (node instanceof String valor) {
            return valor;
        }

        StringBuilder texto = new StringBuilder();

        if (node instanceof JSONObject objeto) {
            if (objeto.has("text")) {
                texto.append(objeto.optString("text")).append(" ");
            }

            JSONArray conteudo = objeto.optJSONArray("content");

            if (conteudo != null) {
                for (int i = 0; i < conteudo.length(); i++) {
                    texto.append(extrairTexto(conteudo.opt(i)));
                }
            }

        } else if (node instanceof JSONArray array) {
            for (int i = 0; i < array.length(); i++) {
                texto.append(extrairTexto(array.opt(i)));
            }
        }

        return texto.toString();
    }

    private String extrairInformacao(Pattern pattern, String texto) {
        Matcher matcher = pattern.matcher(texto);

        if (!matcher.find()) {
            return null;
        }

        return matcher.groupCount() >= 1
                ? matcher.group(1)
                : matcher.group();
    }

    private String normalizar(String valor) {
        if (valor == null) {
            return "";
        }

        return Normalizer.normalize(valor, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .trim()
                .toLowerCase(Locale.ROOT);
    }

    private Timestamp converterData(String data) {
        if (data == null || data.isBlank()) {
            return null;
        }

        try {
            String dataNormalizada = data.replaceFirst(
                    "([+-]\\d{2})(\\d{2})$",
                    "$1:$2"
            );

            return Timestamp.from(
                    OffsetDateTime.parse(dataNormalizada).toInstant()
            );

        } catch (Exception e) {
            throw new IllegalArgumentException(
                    "Não foi possível converter a data do Jira: " + data,
                    e
            );
        }
    }

    private Map<String, Integer> mapearComponentes() {
        Map<String, Integer> componentes = new HashMap<>();

        for (Componente componente : radarDao.listarComponentes()) {
            componentes.put(
                    normalizar(componente.getNome()),
                    componente.getId()
            );
        }

        return componentes;
    }

    private Timestamp buscarDataPrimeiraAtribuicao(String jiraKey) throws Exception {
        int inicio = 0;
        Timestamp primeiraAtribuicao = null;

        while (true) {
            String url = baseUrl
                    + "/rest/api/3/issue/"
                    + URLEncoder.encode(jiraKey, StandardCharsets.UTF_8)
                    + "/changelog?startAt=" + inicio
                    + "&maxResults=100";

            HttpResponse<String> response = executarGet(url);

            if (response.statusCode() != 200) {
                throw new RuntimeException(
                        "Erro ao consultar histórico do Jira. HTTP: "
                                + response.statusCode()
                                + "\nResposta: " + response.body()
                );
            }

            JSONObject resultado = new JSONObject(response.body());
            JSONArray historicos = resultado.optJSONArray("values");

            if (historicos == null || historicos.isEmpty()) {
                break;
            }

            for (int i = 0; i < historicos.length(); i++) {
                JSONObject historico = historicos.getJSONObject(i);

                JSONArray itens = historico.optJSONArray("items");

                if (itens == null) {
                    continue;
                }

                for (int j = 0; j < itens.length(); j++) {
                    JSONObject item = itens.getJSONObject(j);

                    String campo = item.optString("field", "");

                    if (!"assignee".equalsIgnoreCase(campo)) {
                        continue;
                    }

                    if (item.isNull("from") && !item.isNull("to")) {
                        Timestamp data = converterData(
                                historico.optString("created", null)
                        );

                        if (data != null && (
                                primeiraAtribuicao == null
                                        || data.before(primeiraAtribuicao)
                        )) {
                            primeiraAtribuicao = data;
                        }
                    }
                }
            }

            inicio += historicos.length();

            int total = resultado.optInt("total", inicio);

            if (inicio >= total) {
                break;
            }
        }

        return primeiraAtribuicao;
    }

    public int sincronizarChamados() throws Exception {
        Map<String, Integer> componentes = mapearComponentes();

        String nextPageToken = null;
        int chamadosAtualizados = 0;

        do {
            String url = baseUrl + "/rest/api/3/search/jql"
                    + "?jql=" + URLEncoder.encode(
                    jql,
                    StandardCharsets.UTF_8
            )
                    + "&maxResults=100"
                    + "&fields=" + URLEncoder.encode(
                    "description,assignee,status,created,updated,resolutiondate,priority",
                    StandardCharsets.UTF_8
            );

            if (nextPageToken != null) {
                url += "&nextPageToken=" + URLEncoder.encode(
                        nextPageToken,
                        StandardCharsets.UTF_8
                );
            }

            HttpResponse<String> response = executarGet(url);

            if (response.statusCode() != 200) {
                throw new RuntimeException(
                        "Erro ao consultar Jira. HTTP: "
                                + response.statusCode()
                                + "\nResposta: " + response.body()
                );
            }

            JSONObject resultado = new JSONObject(response.body());
            JSONArray tarefas = resultado.optJSONArray("issues");

            if (tarefas != null) {
                for (int i = 0; i < tarefas.length(); i++) {
                    JSONObject tarefa = tarefas.getJSONObject(i);
                    JSONObject fields = tarefa.getJSONObject("fields");

                    String jiraIdTexto = tarefa.optString("id", "");
                    String jiraKey = tarefa.optString("key", "");

                    if (jiraIdTexto.isBlank() || jiraKey.isBlank()) {
                        continue;
                    }

                    Long jiraId = Long.valueOf(jiraIdTexto);

                    String descricao = extrairTexto(
                            fields.opt("description")
                    );

                    String uuid = extrairInformacao(
                            UUID_PATTERN,
                            descricao
                    );

                    String nomeComponente = extrairInformacao(
                            COMPONENT_PATTERN,
                            descricao
                    );

                    if (uuid == null || nomeComponente == null) {
                        continue;
                    }

                    Radar radar = radarDao.buscarPorUuid(uuid);

                    if (radar == null
                            || radar.getStatus() == null
                            || radar.getStatus() != 1) {
                        continue;
                    }

                    Integer idComponente = componentes.get(
                            normalizar(nomeComponente)
                    );

                    if (idComponente == null) {
                        continue;
                    }

                    JSONObject statusObjeto = fields.optJSONObject("status");

                    if (statusObjeto == null) {
                        continue;
                    }

                    JSONObject categoria = statusObjeto.optJSONObject(
                            "statusCategory"
                    );

                    String categoriaStatus = categoria == null
                            ? ""
                            : categoria.optString("key", "");

                    String statusJira = statusObjeto.optString("name", "");

                    StatusChamado status = StatusChamado.deCategoriaJira(
                            categoriaStatus
                    );

                    JSONObject prioridadeObjeto = fields.optJSONObject(
                            "priority"
                    );

                    String prioridadeJira = prioridadeObjeto == null
                            ? ""
                            : prioridadeObjeto.optString("name", "");

                    Prioridade prioridade = Prioridade.deNomeJira(
                            prioridadeJira
                    );

                    JSONObject responsavel = fields.optJSONObject("assignee");

                    String responsavelEmail = responsavel == null
                            ? null
                            : responsavel.optString("emailAddress", null);
                    // print email recebido do Jira para auditoria/diagnóstico
                    if (responsavelEmail != null && !responsavelEmail.isBlank()) {
                        Mensagem.mostrar("INFO - Assignee email extraido do Jira: " + responsavelEmail + " (issue=" + jiraKey + ")");
                    } else {
                        Mensagem.mostrar("INFO - Assignee vazio para issue: " + jiraKey + " -> responsavelEmail permanecerá NULL (nenhuma atribuição automática)");
                    }

                    Timestamp dataAssumido =
                            buscarDataPrimeiraAtribuicao(jiraKey);

                    Timestamp dataResolucao = converterData(
                            fields.isNull("resolutiondate")
                                    ? null
                                    : fields.optString("resolutiondate")
                    );

                    Timestamp dataAtualizacao = converterData(
                            fields.isNull("updated")
                                    ? null
                                    : fields.optString("updated")
                    );

                    // log diagnóstico antes do update: mostra o que foi extraído do Jira
                    try {
                        String diagnostico = String.format(
                                "JiraSync - jiraId=%s jiraKey=%s radarId=%d componente=%d responsavelEmail=%s statusJira=%s prioridade=%s dataAssumido=%s dataResolucao=%s dataAtualizacao=%s",
                                jiraIdTexto, jiraKey, radar.getId(), idComponente,
                                responsavelEmail, statusJira, prioridadeJira,
                                dataAssumido, dataResolucao, dataAtualizacao
                        );
                        Mensagem.mostrar(diagnostico);
                        // não grava em arquivo jira-sync.log (removido a pedido)
                    } catch (Exception ignored) {}

                    int linhas = chamadoDao.atualizarDoJira(
                            jiraId,
                            status.getCodigo(),
                            statusJira,
                            prioridade.getCodigo(),
                            responsavelEmail,
                            dataAssumido,
                            dataResolucao,
                            dataAtualizacao
                    );

                    if (linhas > 0) {
                        chamadosAtualizados++;
                    }
                }
            }

            Object token = resultado.opt("nextPageToken");

            nextPageToken = token instanceof String valor
                    && !valor.isBlank()
                    ? valor
                    : null;

        } while (nextPageToken != null);

        return chamadosAtualizados;
    }
}
