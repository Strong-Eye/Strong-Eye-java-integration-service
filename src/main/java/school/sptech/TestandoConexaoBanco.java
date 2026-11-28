package school.sptech;

import school.sptech.entity.Parametro;
import school.sptech.entity.Radar;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import school.sptech.dao.RadarDao;
import school.sptech.exception.ConfiguracaoInvalidaException;

import java.util.List;

public class TestandoConexaoBanco {

    public static void main(String[] args) {
        try {
            // Sempre ter essas duas variáveis para conseguir dar update e query
            ConexaoBanco conexao = new ConexaoBanco(false);
            JdbcTemplate jdbcTemplate = conexao.getJdbcTemplate();

            RadarDao radarDao = new RadarDao(jdbcTemplate);
            Integer idEmpresa = Integer.valueOf(Configuracao.buscar("EMPRESA_ID", "1"));
            List<Radar> radares = radarDao.listarRadaresAtivos(idEmpresa);

            if (radares.isEmpty()) {
                System.out.println("Nenhum radar ativo encontrado para a empresa " + idEmpresa);
            }

            for (Radar radar : radares) {
                System.out.println(radar);

                for (Parametro parametro : radarDao.buscarParametros(radar.getId())) {
                    System.out.println("   " + parametro);
                }
            }
        } catch (ConfiguracaoInvalidaException e) {
            System.out.println("Configuração inválida: " + e.getMessage());
        } catch (DataAccessException e) {
            System.out.println("Erro ao acessar o banco: " + e.getMessage());
        }
    }
}
