#!/bin/bash

# Definir variáveis
APP_NAME="lumifusion"
APP_VERSION="0.0.1"
JAR_FILE="$APP_NAME-$APP_VERSION.jar"
PROJECT_ROOT="$(pwd)"
TARGET_DIR=".github/deployments"
BACKUP_DIR=".github/backup"
LOG_FILE=".github/logs/deploy.log"

# Função para exibir mensagens com timestamp
log() {
    echo "$(date '+%Y-%m-%d %H:%M:%S') - $1" | tee -a "$LOG_FILE"
}

# Gerar novo JAR com Maven
log "Building the project with Maven..."
mvn clean package -DskipTests

# Verificar se o JAR foi gerado
if [ ! -f "target/$JAR_FILE" ]; then
    log "ERROR: JAR file was not generated. Deployment aborted!"
    exit 1
fi

# Parar a aplicação se estiver em execução
log "Stopping the application..."
pkill -f "$JAR_FILE"

# Criar backup da versão atual
if [ -f "$TARGET_DIR/$JAR_FILE" ]; then
    log "Creating a backup of the current version..."
    cp "$TARGET_DIR/$JAR_FILE" "$BACKUP_DIR/$JAR_FILE-$(date '+%Y%m%d%H%M%S')"
fi

# Copiar o novo JAR para o diretório de deploy
log "Copying a new JAR file to the deployment directory..."
cp "target/$JAR_FILE" "$TARGET_DIR/"

# Navegar para o diretório de deploy
cd "$TARGET_DIR" || exit

# Iniciar a aplicação
log "Starting the application..."
nohup java -jar "$JAR_FILE" > "$LOG_FILE" 2>&1 &

log "Deployment completed successfully."
