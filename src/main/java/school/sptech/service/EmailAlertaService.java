package school.sptech.service;

import org.simplejavamail.api.email.Email;
import org.simplejavamail.api.mailer.Mailer;
import org.simplejavamail.api.mailer.config.TransportStrategy;
import org.simplejavamail.email.EmailBuilder;
import org.simplejavamail.mailer.MailerBuilder;
import school.sptech.Mensagem;

import java.util.Locale;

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
        String assunto = "[ALERTA OPERACIONAL] " + parametro + " fora do padrão";

        String corpoHtml = ("""
                <!DOCTYPE html>
                <html>
                <head>
                    <meta charset="UTF-8"/>
                    <title>Alerta Operacional - Strong-Eye</title>
                
                    <style>
                        body {
                            font-family: Arial, Helvetica, sans-serif;
                            color: #263445;
                            font-size: 13px;
                            margin: 0;
                            padding: 0;
                            background-color: #F3F6FA;
                        }
                
                        .container {
                            max-width: 600px;
                            margin: 25px auto;
                            background-color: #FFFFFF;
                        }
                
                        .header {
                            background-color: #142D4E;
                            color: #FFFFFF;
                            padding: 25px;
                        }
                
                        .brand {
                            font-size: 23px;
                            font-weight: bold;
                            letter-spacing: 1px;
                            margin: 0;
                        }
                
                        .subtitle {
                            color: #C4D5E8;
                            font-size: 11px;
                            margin-top: 6px;
                        }
                
                        .content {
                            padding: 28px 25px;
                        }
                
                        .alert-title {
                            font-size: 20px;
                            color: #C0392B;
                            margin-top: 0;
                            margin-bottom: 12px;
                        }
                
                        .description {
                            color: #526174;
                            font-size: 12px;
                            line-height: 1.6;
                            margin-bottom: 25px;
                        }
                
                        .alert-box {
                            background-color: #FDF2F1;
                            border-left: 4px solid #C0392B;
                            padding: 15px;
                            margin-bottom: 22px;
                        }
                
                        .alert-label {
                            color: #C0392B;
                            font-size: 10px;
                            font-weight: bold;
                            margin-bottom: 7px;
                        }
                
                        .alert-value {
                            color: #263445;
                            font-size: 17px;
                            font-weight: bold;
                        }
                
                        .section-title {
                            font-size: 13px;
                            color: #142D4E;
                            font-weight: bold;
                            border-bottom: 2px solid #DCE5EF;
                            padding-bottom: 8px;
                            margin-top: 25px;
                            margin-bottom: 13px;
                        }
                
                        .info-table {
                            width: 100%;
                            border-collapse: collapse;
                        }
                
                        .info-table td {
                            width: 50%;
                            padding: 13px;
                            background-color: #F3F6FA;
                            border: 3px solid #FFFFFF;
                        }
                
                        .info-label {
                            color: #718096;
                            font-size: 10px;
                            margin-bottom: 7px;
                        }
                
                        .info-value {
                            color: #142D4E;
                            font-size: 16px;
                            font-weight: bold;
                        }
                
                        .limit-value {
                            color: #C0392B;
                        }
                
                        .recommendation {
                            background-color: #F3F6FA;
                            padding: 15px;
                            margin-top: 23px;
                            color: #526174;
                            font-size: 11px;
                            line-height: 1.6;
                        }
                
                        .recommendation strong {
                            color: #142D4E;
                        }
                
                        .footer {
                            padding: 18px 25px;
                            border-top: 1px solid #DCE5EF;
                            color: #8A97A8;
                            font-size: 10px;
                            text-align: center;
                            line-height: 1.6;
                        }
                    </style>
                </head>
                
                <body>
                
                <div class="container">
                
                    <!-- CABEÇALHO -->
                    <div class="header">
                        <p class="brand">STRONG-EYE</p>
                        <p class="subtitle">
                            Sistema de monitoramento e análise operacional
                        </p>
                    </div>
                
                    <!-- CONTEÚDO -->
                    <div class="content">
                
                        <h1 class="alert-title">
                            Alerta Operacional
                        </h1>
                
                            <p class="description">
                            Atenção, Gestor {{NOME_GESTOR}}.
                            <br/>
                            O sistema identificou que o parâmetro <strong>{{PARAMETRO}}</strong>
                            ultrapassou o limite configurado para alertas.
                            É necessária uma verificação da operação.
                        </p>
                
                        <!-- IDENTIFICAÇÃO DO ALERTA -->
                        <div class="alert-box">
                            <div class="alert-label">
                                PARÂMETRO FORA DO PADRÃO
                            </div>
                
                            <div class="alert-value">
                                {{PARAMETRO}}
                            </div>
                        </div>
                
                        <!-- INFORMAÇÕES DO ALERTA -->
                        <h2 class="section-title">
                            Detalhes da ocorrência
                        </h2>
                
                        <table class="info-table">
                            <tr>
                                <td>
                                    <div class="info-label">
                                        VALOR MEDIDO
                                    </div>
                
                                    <div class="info-value">
                                         {{VALOR_MEDIDO}}
                                    </div>
                                </td>
                
                                <td>
                                    <div class="info-label">
                                        LIMITE CONFIGURADO
                                    </div>
                
                                    <div class="info-value limit-value">
                                         {{LIMITE_CONFIGURADO}}
                                    </div>
                                </td>
                            </tr>
                        </table>
                
                        <!-- RECOMENDAÇÃO -->
                        <div class="recommendation">
                            <strong>Recomendação:</strong>
                            Verifique o equipamento ou parâmetro indicado
                            e realize as ações necessárias para normalizar
                            a operação.
                            <br/><br/>
                            O monitoramento deve continuar sendo acompanhado
                            até que os valores retornem ao padrão estabelecido.
                        </div>
                
                    </div>
                
                    <!-- RODAPÉ -->
                    <div class="footer">
                        STRONG-EYE | Notificação automática de monitoramento
                        <br/>
                        Este e-mail foi gerado automaticamente pelo sistema.
                        <br/>
                        Não é necessário responder a esta mensagem.
                    </div>
                
                </div>
                
                </body>
                </html>
                """)
                .replace("%s", "%%s"); // avoid accidental format placeholders

        corpoHtml = corpoHtml.replace("{{NOME_GESTOR}}", nomeGestor == null ? "" : nomeGestor);
        corpoHtml = corpoHtml.replace("{{PARAMETRO}}", parametro == null ? "" : parametro);
        corpoHtml = corpoHtml.replace("{{VALOR_MEDIDO}}", String.format(Locale.US, "%.2f", valorAtual));
        corpoHtml = corpoHtml.replace("{{LIMITE_CONFIGURADO}}", String.format(Locale.US, "%.2f", limite));

        Email email = EmailBuilder.startingBlank()
                .from("Monitoramento Operacional", remetente)
                .to("Gestor", emailGestor)
                .withSubject(assunto)
                .withHTMLText(corpoHtml)
                .buildEmail();

        Mensagem.mostrar("INFO - Enviando e-mail para " + emailGestor + " | assunto: " + assunto);

        try {
            mailer.sendMail(email, true);
            Mensagem.mostrar("INFO - E-mail enviado com sucesso para " + emailGestor);
            gravarLogEnvio(emailGestor, assunto, "SUCCESS", null);
        } catch (Exception e) {
            Mensagem.mostrar("ERRO - Falha ao enviar e-mail para " + emailGestor + ": " + e.getMessage());
            gravarLogEnvio(emailGestor, assunto, "FAILURE", e.getMessage());
            throw e;
        }
    }

    private static synchronized void gravarLogEnvio(String destinatario, String assunto, String resultado, String mensagemErro) {
        try {
            java.nio.file.Path logsDir = java.nio.file.Paths.get("logs");
            if (!java.nio.file.Files.exists(logsDir)) {
                java.nio.file.Files.createDirectories(logsDir);
            }
            java.nio.file.Path logFile = logsDir.resolve("email-send.log");
            String linha = String.format(java.time.format.DateTimeFormatter.ISO_OFFSET_DATE_TIME.format(java.time.OffsetDateTime.now())
                    + " | %s | %s | %s" + (mensagemErro != null ? " | %s" : "\n"), destinatario, assunto, resultado,
                    mensagemErro != null ? mensagemErro : "");
            if (mensagemErro == null) {
                linha = linha.substring(0, linha.length() - 1) + System.lineSeparator();
            }
            java.nio.file.Files.writeString(logFile, linha, java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.APPEND);
        } catch (Exception ignored) {
        }
    }
}
