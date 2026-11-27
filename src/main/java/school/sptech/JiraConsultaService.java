package school.sptech;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.json.JSONArray;
import org.json.JSONObject;

import org.springframework.jdbc.core.JdbcTemplate;

public class JiraConsultaService {

    private final String baseUrl;
    private final String email;
    private final String apiToken;
    private final HttpClient httpClient;
    private final JdbcTemplate jdbcTemplate;

    // Expressão regular para localizar o UUID
    private static final Pattern UUID_PATTERN = Pattern.compile(
            "(?i)\\b[0-9a-f]{8}-(?:[0-9a-f]{4}-){3}[0-9a-f]{12}\\b"
    );

    // Expressão regular para localizar o componente
    private static final Pattern COMPONENT_PATTERN = Pattern.compile(
            "(?i)\\bcomponente\\s*:?\\s*([\\p{L}\\p{N}_-]+)"
    );

    // Essas expressões regulares são os Pattern, eles são como regras, estipula uma regra de filtro nesse caso
    // usado em conjuto de Matcher, o que pesquisa com base na "regra", é possivel fazer a extração que será vista
    // mais para frente.

    // São duas expressões do próprio Java, https://docs.oracle.com/javase/8/docs/api/java/util/regex/Pattern.html

    public JiraConsultaService(String baseUrl, String email, String apiToken, JdbcTemplate jdbcTemplate) {
        this.baseUrl = baseUrl.replaceAll("/+$", "");
        this.email = email;
        this.apiToken = apiToken;
        this.httpClient = HttpClient.newHttpClient();
        this.jdbcTemplate = jdbcTemplate;
    }

    // Gera a autenticação do Jira
    private String gerarAutenticacao() {

        String credenciais = email + ":" + apiToken;

        return "Basic " + Base64.getEncoder().encodeToString(
                credenciais.getBytes(StandardCharsets.UTF_8)
        );
    }

    // Executa requisições GET
    private HttpResponse<String> executarGet(String url)
            throws Exception {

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

    // Extrai UUID ou componente utilizando expressão regular
    private String extrairInformacao(
            Pattern pattern,
            String texto
    ) {

        Matcher matcher = pattern.matcher(texto);

        if (matcher.find()) {

            if (matcher.groupCount() >= 1) {
                return matcher.group(1);
            }

            return matcher.group();
        }

        return null;
    }

    // Percorre a descrição ADF e recupera o texto
    private String extrairTexto(Object node) {

        StringBuilder texto = new StringBuilder();

        if (node == null || node == JSONObject.NULL) {
            return "";
        }

        if (node instanceof String valor) {
            return valor;
        }

        if (node instanceof JSONObject objeto) {

            if (objeto.has("text")) {
                texto.append(objeto.optString("text")).append(" ");
            }

            JSONArray conteudo = objeto.optJSONArray("content");

            if (conteudo != null) {

                for (int i = 0; i < conteudo.length(); i++) {

                    texto.append(
                            extrairTexto(conteudo.opt(i))
                    );
                }
            }

        } else if (node instanceof JSONArray array) {

            for (int i = 0; i < array.length(); i++) {

                texto.append(
                        extrairTexto(array.opt(i))
                );
            }
        }

        return texto.toString();
    }

    // Formata a data para o horário de Brasília
    private String formatarData(String data) {

        if (data == null || data.isBlank()) {
            return "Não identificada";
        }

        try {

            String dataNormalizada = data.replaceFirst(
                    "([+-]\\d{2})(\\d{2})$",
                    "$1:$2"
            );

            OffsetDateTime dataJira =
                    OffsetDateTime.parse(dataNormalizada);

            return dataJira
                    .atZoneSameInstant(
                            ZoneId.of("America/Sao_Paulo")
                    )
                    .format(
                            DateTimeFormatter.ofPattern(
                                    "dd/MM/yyyy HH:mm:ss"
                            )
                    );

        } catch (Exception e) {
            return data;
        }
    }

    // Representa os dados coletados de cada alerta
    // Sempre que tiver alterações de mais ou menos dados, lembrar de alterar essa parte e as demais.
    public record AlertaJira(
            String idJira,
            String uuid,
            String componente,
            String responsavel,
            String status,
            String prioridade,
            String dataCriacao,
            String dataConclusao,
            String dataAtualizacao
    ){} // O record AlertaJira é utilizado para armazenar e transportar as informações de uma
    // tarefa do Jira em um único objeto
    // Ele reúne os dados que são coletados do Jira para facilitar o chamado de cada info coletada, exemplo
    // na prática a seguir:

    public void salvarOuAtualizarAlerta(AlertaJira alerta) {

        // Insert no banco:

        String sql = """
        INSERT INTO alertas_jira (
            id_jira,
            fk_radar,
            fk_usuario_responsavel,
            componente,
            status,
            prioridade,
            data_criacao,
            data_conclusao,
            data_atualizacao
        )
        SELECT
            ?,
            r.id,
            u.id,
            ?,
            ?,
            ?,
            STR_TO_DATE(NULLIF(?, 'Não identificada'), '%d/%m/%Y %H:%i:%s'),
            STR_TO_DATE(NULLIF(?, 'Não identificada'), '%d/%m/%Y %H:%i:%s'),
            STR_TO_DATE(NULLIF(?, 'Não identificada'), '%d/%m/%Y %H:%i:%s')
        FROM radares r
        LEFT JOIN usuarios u
            ON LOWER(TRIM(u.email)) = LOWER(TRIM(?))
        WHERE r.uuid = ?
        ON DUPLICATE KEY UPDATE
            fk_radar = VALUES(fk_radar),
            fk_usuario_responsavel = VALUES(fk_usuario_responsavel),
            componente = VALUES(componente),
            status = VALUES(status),
            prioridade = VALUES(prioridade),
            data_conclusao = VALUES(data_conclusao),
            data_atualizacao = VALUES(data_atualizacao)
            
        """;

        //jdbcTemplate.update(): executa um comando SQL de inserção ou atualização no banco de dados.
        //int linhas: armazena a quantidade de linhas afetadas pela execução.
        int linhas = jdbcTemplate.update(
                sql,
                alerta.idJira(),
                alerta.componente(),
                alerta.status(),
                alerta.prioridade(),
                alerta.dataCriacao(),
                alerta.dataConclusao(),
                alerta.dataAtualizacao(),
                alerta.responsavel(),
                alerta.uuid()
        );

        if (linhas == 0) {
            System.out.println("Radar não encontrado: " + alerta.uuid());
        }
    }



    // Busca as tarefas atribuídas no Jira
    // Também o metodo que deve ser usado no Schedule
    public List<AlertaJira> buscarAlertas() throws Exception {

        // O JQL define os critérios de busca das tarefas no Jira,
        // permitindo filtrar os resultados, como por projeto, status ou data.
        // project = SUP: busca apenas tarefas do projeto identificado pela chave SUP.
        // ORDER BY created ASC: organiza as tarefas pela data de criação, da mais recente para a mais antiga.

        String jql = "project = SUP ORDER BY created DESC";


        // Permite buscar todas as tarefas do Jira em partes,
        // evitando que a consulta fique limitada a uma única página de resultados.
        // Já que quando há muitos chamados, a API divide em páginas.

        String nextPageToken = null;


        List<AlertaJira> alertas = new ArrayList<>();

        do {

            String url = baseUrl + "/rest/api/3/search/jql"
                    + "?jql=" + URLEncoder.encode(
                    jql, StandardCharsets.UTF_8
            )
                    // Define que cada requisição pode retornar até 100 tarefas.
                    + "&maxResults=100"

                    // Importante prestar atenção nessa parte, ela define quais informações das tarefas serão
                    // retornadas pelo Jira:
                    + "&fields=" + URLEncoder.encode(
                    "key,description,assignee,status,created,updated,priority",
                    StandardCharsets.UTF_8
            );

            // Adiciona o token para buscar a próxima página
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
                                + "\nResposta: "
                                + response.body()
                );
            }

            // Aqui começa o "tratamento" de como vai ficar o dado no final ao ser inserido no banco

            JSONObject resultado = new JSONObject(response.body());

            JSONArray tarefas = resultado.getJSONArray("issues");

            for (int i = 0; i < tarefas.length(); i++) {

                JSONObject tarefa = tarefas.getJSONObject(i);

                JSONObject fields = tarefa.getJSONObject("fields");

                JSONObject priorityObj = fields.optJSONObject("priority");

                String prioridade = "Não definida";

                if (priorityObj != null) {
                    prioridade = priorityObj.optString("name", "Não definida");
                }

                if (prioridade.equalsIgnoreCase("Medium")) {
                    prioridade = "Importante";
                } else if (prioridade.equalsIgnoreCase("High") ||
                        prioridade.equalsIgnoreCase("Very High")) {
                    prioridade = "Crítico";
                }


                // Extrai o texto da descrição
                String descricao = extrairTexto(
                        fields.opt("description")
                );
                String idJira = tarefa.optString("key", "Não identificado");

                // Extrai UUID e componente
                String uuid = extrairInformacao(
                        UUID_PATTERN, descricao
                );

                String componente = extrairInformacao(
                        COMPONENT_PATTERN, descricao
                );

                // Considera somente tarefas que representam alertas
                if (uuid == null || componente == null) {
                    continue;
                }

                // Extrai o e-mail do responsável
                JSONObject assignee = fields.optJSONObject("assignee");

                String responsavel = "Não atribuído";

                if (assignee != null) {

                    String emailResponsavel = assignee.optString(
                            "emailAddress", ""
                    );

                    if (!emailResponsavel.isBlank()) {
                        responsavel = emailResponsavel;
                    }
                }

                // Extrai o status
                JSONObject status = fields.optJSONObject("status");

                String statusAlerta = "Não identificado";

                String dataConclusao= null;

                if (status != null) {

                    JSONObject categoria =
                            status.optJSONObject("statusCategory");

                    String categoriaStatus = "";

                    if (categoria != null) {
                        categoriaStatus = categoria.optString("key", "");
                    }

                    // Converte os status em duas categorias
                    if ("done".equalsIgnoreCase(categoriaStatus)) {
                        statusAlerta = "Concluída";
                    } else {
                        statusAlerta = "Em andamento";
                    }

                    if ("done".equalsIgnoreCase(categoriaStatus)){
                        dataConclusao= fields.optString("updated", "");
                    }
                }

                // Extrai as datas de criação e última atualização
                String dataCriacao = fields.optString("created", "");
                String dataAtualizacao = fields.optString("updated", "");


                dataCriacao = formatarData(dataCriacao);
                dataAtualizacao = formatarData(dataAtualizacao);
                dataConclusao = formatarData(dataConclusao);


                // Cria o objeto com os dados do alerta
                AlertaJira alerta = new AlertaJira(
                        idJira,
                        uuid,
                        componente,
                        responsavel,
                        statusAlerta,
                        prioridade,
                        dataCriacao,
                        dataConclusao,
                        dataAtualizacao
                );

                salvarOuAtualizarAlerta(alerta);
                alertas.add(alerta);
            }

            // Verifica se existe outra página
            Object token = resultado.opt("nextPageToken");

            if (token instanceof String s && !s.isBlank()) {
                nextPageToken = s;
            } else {
                nextPageToken = null;
            }

        } while (nextPageToken != null);


        return alertas;
    }


    // Exibe os alertas no terminal, foi utilizado so para teste
    public void exibirAlertas(List<AlertaJira> alertas) {

        System.out.println("\n========================================");
        System.out.println("       ALERTAS COLETADOS DO JIRA");
        System.out.println("========================================");

        if (alertas.isEmpty()) {

            System.out.println("Nenhum alerta encontrado.");
            return;
        }

        int contador = 1;

        for (AlertaJira alerta : alertas) {

            System.out.println("\nALERTA " + contador);

            System.out.println(
                    "ID da Tarefa Jira: " + alerta.idJira
            );


            System.out.println(
                    "UUID do radar: " + alerta.uuid()
            );

            System.out.println(
                    "Componente: " + alerta.componente()
            );

            System.out.println(
                    "Responsável: " + alerta.responsavel()
            );

            System.out.println(
                    "Status: " + alerta.status()
            );

            System.out.println(
                    "Prioridade: " + alerta.prioridade()
            );

            System.out.println(
                    "Data do alerta: " + alerta.dataCriacao()
            );
            System.out.println(
                    "Data da última atualização: " + alerta.dataAtualizacao()
            );

            System.out.println("----------------------------------------");

            contador++;
        }

        System.out.println(
                "\nTotal de alertas coletados: " + alertas.size()
        );

        System.out.println("========================================");
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public String getEmail() {
        return email;
    }

    public String getApiToken() {
        return apiToken;
    }

    public HttpClient getHttpClient() {
        return httpClient;
    }
}