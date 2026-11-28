package school.sptech;

import school.sptech.entity.Leitura;
import school.sptech.entity.Parametro;
import school.sptech.entity.Radar;
import school.sptech.dao.RadarDao;
import school.sptech.exception.ConfiguracaoInvalidaException;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class VerificadorDeAlertas {

    private final RadarDao radarDao;
    private final Set<String> alertasAbertos = new HashSet<>();

    public VerificadorDeAlertas(RadarDao radarDao) {
        this.radarDao = radarDao;
    }

    public void verificarLeituras(List<Leitura> leituras) {
        String uuidAtual = null;
        Radar radar = null;
        List<Parametro> parametros = new ArrayList<>();

        for (Leitura leitura : leituras) {
            if (!leitura.getUuid().equals(uuidAtual)) {
                uuidAtual = leitura.getUuid();
                radar = buscarRadarAtivo(uuidAtual);

                if (radar != null) {
                    parametros = buscarParametros(radar);
                }
            }

            if (radar == null) {
                continue;
            }

            for (Parametro parametro : parametros) {
                verificarParametro(radar, parametro, leitura);
            }
        }
    }

    public int getTotalDeAlertas() {
        return alertasAbertos.size();
    }

    private Radar buscarRadarAtivo(String uuid) {
        Radar radar = radarDao.buscarPorUuid(uuid);

        if (radar == null) {
            Mensagem.mostrar("AVISO - Radar com UUID " + uuid + " não está cadastrado no banco");
            return null;
        }

        if (radar.getStatus() == 0) {
            Mensagem.mostrar(String.format("AVISO - RADAR-%d (%s) está desativado, leituras ignoradas",
                    radar.getId(), radar.getModelo()));
            return null;
        }

        return radar;
    }

    private List<Parametro> buscarParametros(Radar radar) {
        List<Parametro> parametros = radarDao.buscarParametros(radar.getId());
        Mensagem.mostrar(String.format("INFO - RADAR-%d (%s): %d parâmetro(s) cadastrado(s)",
                radar.getId(), radar.getModelo(), parametros.size()));
        return parametros;
    }

    private void verificarParametro(Radar radar, Parametro parametro, Leitura leitura) {
        String chaveDoAlerta = radar.getId() + "-" + parametro.getNome();
        if (alertasAbertos.contains(chaveDoAlerta)) {
            return;
        }

        Double valor = leitura.getValorPorComponente(parametro.getNome());
        if (valor == null) {
            return;
        }

        String situacao;
        Double limite;

        if (valor > parametro.getValorMaximo()) {
            situacao = "acima do limite máximo";
            limite = parametro.getValorMaximo();
        } else if (valor < parametro.getValorMinimo()) {
            situacao = "abaixo do limite mínimo";
            limite = parametro.getValorMinimo();
        } else {
            return;
        }

        alertasAbertos.add(chaveDoAlerta);
        gerarAlerta(radar, parametro.getNome().toUpperCase(), valor, situacao, limite, leitura.getDataHora());
    }

    private void gerarAlerta(Radar radar, String componente, Double valor, String situacao, Double limite, String dataHora) {
        Mensagem.mostrar(String.format("ALERTA - %s do RADAR-%d (%s) em %.2f, %s de %.2f (leitura de %s)",
                componente, radar.getId(), radar.getModelo(), valor, situacao, limite, dataHora));

        String resumo = String.format("Alerta RADAR-%d - %s %s (%.2f)",
                radar.getId(), componente, situacao, valor);

        String descricao = String.format("O componente %s do RADAR-%d (modelo %s, UUID %s) registrou %.2f em %s, %s de %.2f.",
                componente, radar.getId(), radar.getModelo(), radar.getUuid(), valor, dataHora, situacao, limite);

        abrirChamadoNoJira(resumo, descricao);
    }

    private void abrirChamadoNoJira(String resumo, String descricao) {
        try {
            JiraService jira = new JiraService(
                    Configuracao.buscar("JIRA_BASE_URL"),
                    Configuracao.buscar("JIRA_EMAIL"),
                    Configuracao.buscar("JIRA_API_TOKEN"),
                    Configuracao.buscar("JIRA_PROJECT_KEY", "SUP"),
                    Configuracao.buscar("JIRA_ISSUE_TYPE", "Task")
            );
            jira.criarSolicitacao(resumo, descricao);
        } catch (ConfiguracaoInvalidaException e) {
            Mensagem.mostrar("AVISO - Chamado não aberto no Jira: " + e.getMessage());
        } catch (Exception e) {
            Mensagem.mostrar("ERRO - Falha ao criar solicitação no Jira: " + e.getMessage());
        }
    }
}
