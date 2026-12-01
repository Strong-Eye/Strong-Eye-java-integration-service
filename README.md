<p align="center">
  <img src="https://raw.githubusercontent.com/Strong-Eye/strong-eye/main/public/assets/icon/logo.png" alt="Logo do Strong Eye" width="320">
</p>

<h1 align="center">Strong Eye — Serviço de Integração (Java)</h1>

<p align="center">
  Lê as leituras dos radares no S3, detecta problemas de hardware, envia alertas por e-mail e abre chamados no Jira.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white" alt="Java 21">
  <img src="https://img.shields.io/badge/Maven-C71A36?logo=apachemaven&logoColor=white" alt="Maven">
  <img src="https://img.shields.io/badge/MySQL-4479A1?logo=mysql&logoColor=white" alt="MySQL">
  <img src="https://img.shields.io/badge/AWS-S3-FF9900?logo=amazons3&logoColor=white" alt="AWS S3">
  <img src="https://img.shields.io/badge/Jira-0052CC?logo=jira&logoColor=white" alt="Jira">
</p>

<p align="center">
  <b>Projeto do 2º semestre do Bacharelado em Ciência da Computação — SPTech</b>
</p>

---

## 📖 Sobre

Este repositório contém o **serviço de integração em Java** do **Strong Eye**, sistema de monitoramento contínuo do hardware de radares eletrônicos (CPU, RAM, Disco e Rede).

Ele é parte de um projeto dividido em repositórios separados. A aplicação web (API Node.js, banco de dados e dashboards) está em **[Strong-Eye/strong-eye](https://github.com/Strong-Eye/strong-eye)**.

```
 Radares ──► Captura (Python / EC2) ──► CSVs no S3
                                           │
                                           ▼
                             Serviço de integração (este repositório)
                               │        │        │
                               │        │        └──► Jira (chamados)
                               │        └───────────► E-mail (alertas aos gestores)
                               ▼
                             MySQL ──► Aplicação web (strong-eye)
```

## 🛠️ Tecnologias

- **Java 21** e **Maven** (empacotamento em JAR único com o Shade Plugin)
- **Spring JDBC** e **Commons DBCP2** para acesso ao MySQL
- **AWS SDK for Java (S3)** para leitura dos arquivos
- **Simple Java Mail** para o envio de alertas
- **org.json** para a integração com a API do Jira
- **dotenv-java** para leitura de configurações

## ⚙️ Funcionamento

1. **Ingestão:** a cada `INGEST_INTERVAL_MINUTES` (padrão 60), lista os arquivos `.csv` do bucket S3 e lê as novas leituras.
2. **Verificação:** para cada radar ativo (identificado pelo UUID), compara CPU, RAM, Disco e Rede com os parâmetros cadastrados. Só leituras mais novas que a última já processada são avaliadas.
3. **Alertas:** ao ultrapassar o limite de alerta, grava o alerta no banco e envia e-mail aos gestores da empresa (assunto `[ALERTA OPERACIONAL] ... fora do padrão`), respeitando uma carência de 30 minutos entre alertas do mesmo componente.
4. **Chamados:** ao ultrapassar o limite de chamado, abre um chamado no Jira da empresa. A prioridade é **Alta** quando o valor passa do limite em 5 ou mais pontos, e **Média** nos demais casos.
5. **Sincronização com o Jira:** a cada `SYNC_INTERVAL_MINUTES` (padrão 30), atualiza no banco o status e a prioridade dos chamados de cada empresa integrada.

Cada tarefa roda em um agendador próprio e nunca se sobrepõe a uma execução anterior.

### Formato do CSV esperado

Arquivos separados por `;`, com cabeçalho e 12 colunas:

```
maquina;uuid;cpu;ram;disco;bytes_enviados_inicio;bytes_enviados_fim;intervalo_seg;total_processos;total_threads;top_processos;data_hora
```

Linhas com menos de 12 colunas, sem UUID ou com `data_hora` inválida são ignoradas com aviso no log.

### Como executar

Requisitos: **Java 21**, **Maven** e um MySQL com o banco `strong_eye` já criado (use o `script-tabelas.sql` do [repositório principal](https://github.com/Strong-Eye/strong-eye/blob/main/src/database/script-tabelas.sql)).

```bash
# Gerar o JAR executável
mvn clean package

# Executar (com as variáveis de ambiente configuradas)
java -jar target/strong-eye-radar.jar
```

Também é possível rodar sem empacotar, com `mvn compile exec:java`.

As configurações são lidas de variáveis de ambiente ou de um arquivo `.env` na raiz do projeto. Há um modelo pronto em `executar-aws.exemplo.sh`: copie para `executar-aws.sh`, preencha os valores e execute. Esse arquivo e o `.env` estão no `.gitignore`, então não vão para o GitHub.

### Variáveis de ambiente

| Variável | Obrigatória | Padrão | Descrição |
| --- | :---: | --- | --- |
| `DB_HOST` | não | `localhost` | Host do MySQL |
| `DB_PORT` | não | `3306` | Porta do MySQL |
| `DB_DATABASE` | não | `strong_eye` | Nome do banco |
| `DB_USER` | sim | — | Usuário do MySQL |
| `DB_PASSWORD` | sim | — | Senha do MySQL |
| `BUCKET_NAME` | sim | — | Nome do bucket S3 |
| `BUCKET_PREFIXO` | não | `gold/` | Pasta (prefixo) onde estão os CSVs |
| `AWS_REGION` | não | `us-east-1` | Região da AWS |
| `AWS_ACCESS_KEY_ID`, `AWS_SECRET_ACCESS_KEY`, `AWS_SESSION_TOKEN` | não | credenciais padrão da AWS | Credenciais explícitas (o token só é necessário em credenciais temporárias) |
| `SMTP_HOST`, `SMTP_USER`, `SMTP_PASS` | sim | — | Servidor e conta usados no envio de e-mails |
| `SMTP_PORT` | não | `587` | Porta SMTP |
| `INGEST_INTERVAL_MINUTES` | não | `60` | Intervalo da ingestão |
| `SYNC_INTERVAL_MINUTES` | não | `30` | Intervalo da sincronização com o Jira |
| `JIRA_SYNC_JQL` | não | vazio | Filtro JQL opcional da sincronização |
| `CSV_FUSO` | não | `UTC` | Fuso horário das datas dos CSVs |

A conexão com o Jira de cada empresa (URL, e-mail, token, chave do projeto e tipo de tarefa) fica na tabela `integracao_jira` do banco, e não em variável de ambiente.

## 📁 Estrutura do projeto

```
src/main/java/school/sptech/
├── Main.java               # Ponto de entrada e agendamento dos jobs
├── Verificador.java        # Regras de alerta e abertura de chamados
├── LeitorBucket.java       # Leitura dos CSVs no S3
├── LeitorCsv.java          # Interpretação do CSV
├── Configuracao.java       # Leitura de variáveis de ambiente / .env
├── ConexaoBanco.java       # Conexão com o MySQL
├── dao/                    # Acesso ao banco (radares, alertas, chamados, leituras...)
├── entity/                 # Entidades (Radar, Leitura, Alerta, Chamado...)
├── enums/                  # Prioridade, StatusChamado, TipoAlerta
├── exception/              # Exceções de configuração
├── provider/               # Clientes do S3 e do Jira
└── service/                # E-mail e integração com o Jira
```

## 👥 Equipe

- Guilherme Polizello
- Jhenifer Tavares
- Matheus Rosa
- Matheus Gonçalves
- Nicholas Visentini
- Rafaela Fukuda

---

<p align="center">Projeto do 2º semestre do Bacharelado em Ciência da Computação — <b>SPTech (São Paulo Tech School)</b>.</p>
