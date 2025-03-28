#!/bin/bash

TARGET_DIR=".github/deployments"
BACKUP_DIR=".github/backup"
LOG_FILE=".github/logs/deploy.log"

log() {
    echo "$(date '+%Y-%m-%d %H:%M:%S') - $1" | tee -a "$LOG_FILE"
}

# Gerar os arquivos JAR usando Maven
log "Building JAR files with Maven..."
mvn clean package || { log "Maven build failed!"; exit 1; }

# Parar todas as aplicações em execução
log "Stopping all running applications..."
pkill -f "java -jar" || log "No running applications found."

# Criar backup das versões atuais
log "Creating backups of the current versions..."
mkdir -p "$BACKUP_DIR"
for jar in "$TARGET_DIR"/*.jar; do
    if [ -f "$jar" ]; then
        cp "$jar" "$BACKUP_DIR/$(basename "$jar" .jar)-$(date '+%Y%m%d%H%M%S').jar"
    fi
done

# Mover os novos JARs para o diretório de deploy
log "Deploying new versions..."
mkdir -p "$TARGET_DIR"
find target -name "*.jar" -exec mv {} "$TARGET_DIR/" \;

# Iniciar todas as aplicações
log "Starting all applications..."
for deployed_jar in "$TARGET_DIR"/*.jar; do
    nohup java -jar "$deployed_jar" > "${deployed_jar%.jar}.log" 2>&1 &
    log "Started $(basename "$deployed_jar")"
done

log "Deployment completed successfully."
