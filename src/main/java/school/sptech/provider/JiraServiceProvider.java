package school.sptech.provider;

import school.sptech.service.JiraChamadoService;
import school.sptech.service.JiraConsultaService;
import school.sptech.Mensagem;
import school.sptech.dao.IntegracaoJiraDao;
import school.sptech.entity.EmpresaIntegracaoJira;
import school.sptech.exception.ConfiguracaoInvalidaException;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

public class JiraServiceProvider {
    private final IntegracaoJiraDao integracaoJiraDao;
    private final Map<Integer, JiraChamadoService> chamadoCache = new ConcurrentHashMap<>();
    private final Map<Integer, JiraConsultaService> consultaCache = new ConcurrentHashMap<>();

    public JiraServiceProvider(IntegracaoJiraDao integracaoJiraDao) {
        this.integracaoJiraDao = integracaoJiraDao;
    }

    public JiraChamadoService getChamadoService(Integer idEmpresa) throws ConfiguracaoInvalidaException {
        if (idEmpresa == null) throw new ConfiguracaoInvalidaException("Empresa não informada");
        return chamadoCache.computeIfAbsent(idEmpresa, this::criarChamadoParaEmpresa);
    }

    public JiraConsultaService getConsultaService(Integer idEmpresa, String jql, school.sptech.dao.ChamadoDao chamadoDao, school.sptech.dao.RadarDao radarDao) throws ConfiguracaoInvalidaException {
        if (idEmpresa == null) throw new ConfiguracaoInvalidaException("Empresa não informada");
        return consultaCache.computeIfAbsent(idEmpresa, k -> criarConsultaParaEmpresa(k, jql, chamadoDao, radarDao));
    }

    private JiraChamadoService criarChamadoParaEmpresa(Integer idEmpresa) {
        try {
            EmpresaIntegracaoJira cfg = integracaoJiraDao.buscarPorEmpresa(idEmpresa);
            if (cfg != null) {
                Mensagem.mostrar("INFO - JiraChamadoService criado para empresa " + idEmpresa);
                return new JiraChamadoService(
                        cfg.getJiraBaseUrl(),
                        cfg.getJiraEmail(),
                        cfg.getJiraApiToken(),
                        cfg.getJiraProjectKey(),
                        cfg.getJiraIssueType()
                );
            } else {
                Mensagem.mostrar("AVISO - nenhuma configuração JIRA encontrada no banco para empresa " + idEmpresa);
            }
        } catch (Exception e) {
            Mensagem.mostrar("AVISO - falha ao carregar integração JIRA para empresa " + idEmpresa + ": " + e.getMessage());
        }
        return null;
    }

    private JiraConsultaService criarConsultaParaEmpresa(Integer idEmpresa, String jql, school.sptech.dao.ChamadoDao chamadoDao, school.sptech.dao.RadarDao radarDao) {
        try {
            EmpresaIntegracaoJira cfg = integracaoJiraDao.buscarPorEmpresa(idEmpresa);
            if (cfg != null) {
                String jqlToUse = cfg.getJiraSyncJql();
                if (jqlToUse == null || jqlToUse.isBlank()) {
                    // fallback seguro para project key
                    String project = cfg.getJiraProjectKey();
                    jqlToUse = project != null && !project.isBlank() ? "project = " + project + " AND updated >= -1d" : "updated >= -1d";
                }
                Mensagem.mostrar("INFO - JiraConsultaService criado para empresa " + idEmpresa + " usando JQL: " + jqlToUse);
                return new JiraConsultaService(
                        cfg.getJiraBaseUrl(),
                        cfg.getJiraEmail(),
                        cfg.getJiraApiToken(),
                        jqlToUse,
                        chamadoDao,
                        radarDao
                );
            } else {
                Mensagem.mostrar("AVISO - nenhuma configuração JIRA encontrada no banco para empresa " + idEmpresa);
            }
        } catch (Exception e) {
            Mensagem.mostrar("AVISO - falha ao criar JiraConsultaService para empresa " + idEmpresa + ": " + e.getMessage());
        }
        return null;
    }

    public void invalidate(Integer idEmpresa) {
        chamadoCache.remove(idEmpresa);
        consultaCache.remove(idEmpresa);
    }
}
