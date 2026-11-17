
#Banco de dados (MySQL no Docker)
export DB_HOST=localhost
export DB_PORT=3306
export DB_DATABASE=strong_eye
export DB_USER=
export DB_PASSWORD=

#Bucket S3
export BUCKET_NAME=
export BUCKET_PREFIXO=

#Credenciais da AWS
export AWS_ACCESS_KEY_ID=TROCAR
export AWS_SECRET_ACCESS_KEY=TROCAR
export AWS_SESSION_TOKEN=TROCAR

#Jira
export JIRA_BASE_URL=
export JIRA_EMAIL=
export JIRA_API_TOKEN=
export JIRA_PROJECT_KEY=SUP
export JIRA_ISSUE_TYPE=Task

java -jar target/strong-eye-radar.jar
