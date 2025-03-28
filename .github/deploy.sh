#!/bin/bash

# Definir variáveis
APP_NAME="lumifusion"
APP_VERSION="0.0.1"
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

# Definir os nomes dos JARs esperados nos módulos
JAR_FILES=(
    "shodrone.app1/target/shodrone.app1-$APP_VERSION.jar"
    "jobs4u.app2/target/jobs4u.app2-$APP_VERSION.jar"
    "shodrone.util.ci/target/shodrone.util.ci-$APP_VERSION.jar"
)

# Verificar se os JARs foram gerados
for JAR in "${JAR_FILES[@]}"; do
    if [ ! -f "$JAR" ]; then
        log "ERROR: JAR file $JAR was not generated. Deployment aborted!"
        exit 1
    fi
done

# Parar as aplicações se estiverem em execução
log "Stopping the applications..."
for JAR in "${JAR_FILES[@]}"; do
    pkill -f "$JAR"
done

# Criar backup das versões atuais
for JAR in "${JAR_FILES[@]}"; do
    if [ -f "$TARGET_DIR/$(basename $JAR)" ]; then
        log "Creating a backup of the current version: $(basename $JAR)..."
        cp "$TARGET_DIR/$(basename $JAR)" "$BACKUP_DIR/$(basename $JAR)-$(date '+%Y%m%d%H%M%S')"
    fi
done

# Copiar os novos JARs para o diretório de deploy
log "Copying new JAR files to the deployment directory..."
for JAR in "${JAR_FILES[@]}"; do
    cp "$JAR" "$TARGET_DIR/"
done

# Navegar para o diretório de deploy
cd "$TARGET_DIR" || exit

# Iniciar as aplicações
log "Starting the applications..."
for JAR in "${JAR_FILES[@]}"; do
    nohup java -jar "$(basename $JAR)" > "$LOG_FILE" 2>&1 &
done

log "Deployment completed successfully."
