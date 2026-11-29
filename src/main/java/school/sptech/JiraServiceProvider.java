package school.sptech;

import school.sptech.dao.IntegracaoJiraDao;
import school.sptech.entity.EmpresaIntegracaoJira;
import school.sptech.exception.ConfiguracaoInvalidaException;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

/**
 * JiraServiceProvider: fornece instâncias configuradas de serviços relacionados ao Jira
 * (JiraChamadoService e JiraConsultaService) a partir das credenciais em integracao_jira.
 * Mantém cache por empresa.
 */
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
                Mensagem.mostrar("INFO - JiraConsultaService criado para empresa " + idEmpresa);
                return new JiraConsultaService(
                        cfg.getJiraBaseUrl(),
                        cfg.getJiraEmail(),
                        cfg.getJiraApiToken(),
                        jql,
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
