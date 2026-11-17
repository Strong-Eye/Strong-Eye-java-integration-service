package school.sptech;

import org.apache.commons.dbcp2.BasicDataSource;
import org.springframework.jdbc.core.JdbcTemplate;

public class ConexaoBanco {

    // Variáveis
    private final JdbcTemplate jdbcTemplate;
    private final BasicDataSource basicDataSource;

    public ConexaoBanco(boolean bancoLocal) {
        BasicDataSource dataSource = new BasicDataSource();

        if (bancoLocal) {
            dataSource.setDriverClassName("org.h2.Driver");
            dataSource.setUrl("jdbc:h2:mem:strong_eye;MODE=MySQL;DB_CLOSE_DELAY=-1");
            dataSource.setUsername("sa");
            dataSource.setPassword("");
        } else {
            String host = Configuracao.buscar("DB_HOST", "localhost");
            String porta = Configuracao.buscar("DB_PORT", "3306");
            String banco = Configuracao.buscar("DB_DATABASE", "strong_eye");

            dataSource.setDriverClassName("com.mysql.cj.jdbc.Driver");
            dataSource.setUrl("jdbc:mysql://" + host + ":" + porta + "/" + banco); //Caminho
            dataSource.setUsername(Configuracao.buscar("DB_USER")); //Usuário
            dataSource.setPassword(Configuracao.buscar("DB_PASSWORD")); //Senha
        }

        this.basicDataSource = dataSource;
        this.jdbcTemplate = new JdbcTemplate(dataSource);

        if (bancoLocal) {
            jdbcTemplate.execute("RUNSCRIPT FROM 'classpath:banco-local.sql'");
        }
    }

    public BasicDataSource getBasicDataSource() {
        return basicDataSource;
    }

    public JdbcTemplate getJdbcTemplate() {
        return jdbcTemplate;
    }
}
