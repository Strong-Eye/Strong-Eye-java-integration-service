package school.sptech;

import org.simplejavamail.api.email.Email;
import org.simplejavamail.api.mailer.Mailer;
import org.simplejavamail.api.mailer.config.TransportStrategy;
import org.simplejavamail.email.EmailBuilder;
import org.simplejavamail.mailer.MailerBuilder;

public class EmailAlertaService {
    private final Mailer mailer;
    private final String remetente;

    public EmailAlertaService(String host, int porta, String usuario, String senha) {
        this.remetente = usuario;
        this.mailer = MailerBuilder
                .withSMTPServer(host, porta, usuario, senha)
                .withTransportStrategy(TransportStrategy.SMTP_TLS)
                .buildMailer();
    }

    public void enviarAlerta(String emailGestor, String nomeGestor, String parametro, double valorAtual, double limite) {
        String assunto = String.format("[ALERTA OPERACIONAL] %s fora do padrão", parametro);

        String corpoHtml = String.format("""
                <h3>Atenção, Gestor %s</h3>
                <p>Um parâmetro da operação ultrapassou o limite definido para alertas:</p>
                <ul>
                    <li><strong>Parâmetro:</strong> %s</li>
                    <li><strong>Valor medido:</strong> %.2f</li>
                    <li><strong>Limite esperado:</strong> %.2f</li>
                </ul>
                <p>Verifique o sistema imediatamente.</p>
                """, nomeGestor, parametro, valorAtual, limite);

        Email email = EmailBuilder.startingBlank()
                .from("Monitoramento Operacional", remetente)
                .to("Gestor", emailGestor)
                .withSubject(assunto)
                .withHTMLText(corpoHtml)
                .buildEmail();

        mailer.sendMail(email, true);
    }
}
