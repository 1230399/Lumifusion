#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <unistd.h>
#include <time.h>
#include <signal.h>
#include "core.h"
#include <sys/wait.h>
#include "../utils/utils.h"
#include <bits/types/sigset_t.h>
#include <asm-generic/signal-defs.h>

int collisionCount = 0;
int droneNumber;
int treshold;
int timesteps;
volatile sig_atomic_t sync_received = 0;

void executeMovementScript(int droneI);
int checkCollision(int x, int y, int z, int droneId, int timestamp);
void handleCollisionSignal();
void handleSyncSignal();
void logFinalStatus();
char* getDroneIdByIndex(int index);

int initializeSimulation(int numDrones, int gridSize, int collisionThreshold, int maxTimesteps) {
    writeGlobalInfo(numDrones, gridSize, collisionThreshold);
    // Alocações de espaço e inicialização para a grid e os drones
    alocateSpace(gridSize);
    allocateDrones(numDrones);
    droneNumber = numDrones;
    treshold = collisionThreshold;
    timesteps = maxTimesteps;

    // Configuração do sinal para lidar com colisões
    struct sigaction sa;
    sa.sa_handler = handleCollisionSignal;
    sigemptyset(&sa.sa_mask);
    sa.sa_flags = 0;
    sigaction(SIGUSR1, &sa, NULL);

    // Configuração do sinal para sincronização
    struct sigaction sa_sync;
    sa_sync.sa_handler = handleSyncSignal;
    sigemptyset(&sa_sync.sa_mask);
    sa_sync.sa_flags = 0;
    sigaction(SIGUSR2, &sa_sync, NULL);

    if (drones == NULL) {
        writeInLog("ERROR: Failed to allocate memory for drones.");
        perror("ERROR: Failed to allocate memory for drones.");
        exit(1);
    }

    // Criar pipes bidirecionais para comunicação entre pai e filho
    for (int i = 0; i < droneNumber; i++) {
        int c2p[2]; // child to parent
        int p2c[2]; // parent to child (for sync acknowledgment)
        
        if (pipe(c2p) == -1 || pipe(p2c) == -1) {
            writeInLog("ERROR: Failed to create pipes.");
            perror("ERROR: Failed to create pipes.");
            free(drones);
            exit(1);
        }

        pid_t pid = fork();
        if (pid == -1) {
            writeInLog("ERROR: The system was not able to create the drone process.");
            perror("ERROR: The system was not able to create the drone process.");
            free(drones);
            exit(1);
        }

        drones[i].pid = pid;
        // filho para o pai - posições
        drones[i].c2p[0] = c2p[0];
        drones[i].c2p[1] = c2p[1];
        
        // pai para filho - sincronização
        drones[i].p2c[0] = p2c[0];
        drones[i].p2c[1] = p2c[1];

        if (pid == 0) {
            // FILHO: fecha leitura do filho->pai e escrita do pai->filho
            close(c2p[0]);
            close(p2c[1]);
            executeMovementScript(i);
            exit(0);
        } else {
            // PAI: fecha escrita do filho->pai e leitura do pai->filho
            close(c2p[1]);
            close(p2c[0]);
        }
    }

    for (int t = 0; t < timesteps; t++) {
        // faz reset da grid
        cleanGrid();
        //printf("INFO: Starting timestep %d", t);
        
        // Processa cada drone para este timestep
        for (int i = 0; i < droneNumber; i++) {
            char buffer[256];
            // leitura do pipe
            ssize_t bytes_read = read(drones[i].c2p[0], buffer, sizeof(buffer));
            
            if (bytes_read <= 0) {
                //printf("ERROR: Failed to read position from drone %s", getDroneIdByIndex(i));
                continue;
            }
            
            buffer[bytes_read] = '\0';  // Ensure null termination
            
            int x, y, z;
            long timestamp;
            sscanf(buffer, "%d %d %d %ld", &x, &y, &z, &timestamp);
            
            /*
            char logMsg[256];
            snprintf(logMsg, sizeof(logMsg), "DEBUG: Received position from drone %s at time %ld: (%d, %d, %d)", 
                     getDroneIdByIndex(i), timestamp, x, y, z);
            writeInLog(logMsg);*/

            if (checkCollision(x, y, z, i, timestamp) == 0) {
                drones[i].position.x = x;
                drones[i].position.y = y;
                drones[i].position.z = z;
                drones[i].position.timestamp = timestamp;
                space[x][y][z] = i;         
            } else {
                // se houver colisão, manda o sinal para o drone
                kill(drones[i].pid, SIGUSR1);
                // aumenta o numero de colisões
                collisionCount++;

                // verifica o threshold
                if (collisionCount >= treshold) {
                    writeInLog("ERROR: Collision threshold exceeded. Terminating simulation.");
                    for (int j = 0; j < droneNumber; j++) {
                        // termina os processos dos drones (sinal SIGTERM)
                        kill(drones[j].pid, SIGTERM);
                    }
                    logFinalStatus();
                    freeDrones();
                    freeSpace();
                    char resultMessage[100];
                    snprintf(resultMessage, sizeof(resultMessage), "SIMULATION-RESULT: Failed (threshold exceeded) with %d collisions.", collisionCount);
                    writeInLog(resultMessage);
                    exit(1);
                }
            }
        }
        
        //printf("INFO: All drones processed for timestep %d, signaling for next timestep", t);
        
        // Sincroniza os drones para o próximo timestamp usando sinal SIGUSR2 e aguarda ACK
        for (int i = 0; i < droneNumber; i++) {
            // envia sinal para continuar - SIGUSR2
            kill(drones[i].pid, SIGUSR2);
            
            // aguarda confirmação de que o drone recebeu o sinal
            char ack[8];
            read(drones[i].c2p[0], ack, sizeof(ack));
        }
        
        //printf("INFO: Completed timestep %d", t);
    }

    // Espera todos os drones terminarem
    for (int i = 0; i < droneNumber; i++) {
        int status;
        waitpid(drones[i].pid, &status, 0);
        //printf("INFO: Drone %s has terminated", getDroneIdByIndex(i));
    }

    // Verifica se algum drone terminou com estado UNVERIFIED e atualiza para SAFE
    for (int i = 0; i < droneNumber; i++) {
        if (drones[i].status == UNVERIFIED) {
            drones[i].status = SAFE;
        }
    }
    logFinalStatus(); // Loga o status final dos drones

    // Libera os recursos alocados
    freeDrones();
    freeSpace();
    writeInLog("INFO: Simulation Completed Successfully!");

    char resultMessage[100];
    snprintf(resultMessage, sizeof(resultMessage), "SIMULATION-RESULT: Passed with %d collisions.", collisionCount);
    writeInLog(resultMessage);

    return 0;
}

void executeMovementScript(int droneI) {
    // configura o handler para SIGUSR2
    struct sigaction sa_sync;
    sa_sync.sa_handler = handleSyncSignal;
    sigemptyset(&sa_sync.sa_mask);
    sa_sync.sa_flags = 0;
    sigaction(SIGUSR2, &sa_sync, NULL);

    for (long t = 0; t < timesteps; t++) { 
        // vai buscar a posição do droneI no tempo t
        Position pos = get_drone_position_by_index_and_timestep(droneI, t);
        int x = pos.x;
        int y = pos.y;
        int z = pos.z;
        
        // Envia posição pelo pipe
        char position[256];
        snprintf(position, sizeof(position), "%d %d %d %ld", x, y, z, t);
        write(drones[droneI].c2p[1], position, strlen(position) + 1);
        
        // Apenas depois de enviar a posição, imprime no terminal
        //printf("Drone %s: Position at time %ld: (%d, %d, %d)\n", 
        //       getDroneIdByIndex(droneI), t, x, y, z);
        fflush(stdout);  // Garante que a saída é impressa imediatamente
        
        // Zera a flag de sincronização
        sync_received = 0;
        
        // Espera pelo sinal SIGUSR2 do pai
        while (!sync_received) {
            pause();
        }
        
        // Confirma ao pai que recebeu o sinal de sincronização
        const char *ack = "ACK";
        write(drones[droneI].c2p[1], ack, strlen(ack) + 1);
    }
    
    // Fecha o pipe antes de terminar o processo
    close(drones[droneI].c2p[1]);
    close(drones[droneI].p2c[0]);
}

int checkCollision(int x, int y, int z, int droneId, int timestamp) {
    // Se houver um drone naquele local, e se não for o mesmo drone, registra a colisão
    if (space[x][y][z] != -1 && space[x][y][z] != droneId) {
        int otherDroneId = space[x][y][z];
        char logMessage[256];
        snprintf(logMessage, sizeof(logMessage), "COLLISION: Drone %s collided with Drone %s at position (%d, %d, %d). Timestamp: %d.", 
                getDroneIdByIndex(droneId), getDroneIdByIndex(otherDroneId), x, y, z, timestamp);
        writeInLog(logMessage);
        // Imprime erro a vermelho no terminal
        fprintf(stderr, "\033[1;31m%s\033[0m\n", logMessage);

        // Set status of both drones to WARNING
        if (droneId >= 0 && droneId < droneNumber) {
            drones[droneId].status = WARNING;
        }
        if (otherDroneId >= 0 && otherDroneId < droneNumber) {
            drones[otherDroneId].status = WARNING;
        }

        return 1; // Retorna flag 1 - há colisão
    } else {
        return 0; // Sem colisão
    }
}

void handleCollisionSignal() {
    // Block all signals except SIGUSR1 while handling
    sigset_t block_mask, old_mask;
    sigfillset(&block_mask);
    sigdelset(&block_mask, SIGUSR1); // Allow SIGUSR1 itself

    sigprocmask(SIG_SETMASK, &block_mask, &old_mask);
    
    // Apenas processa o sinal - não precisa fazer nada aqui
    // A colisão já foi tratada no processo pai
    
    sigprocmask(SIG_SETMASK, &old_mask, NULL);
}

void handleSyncSignal() {
    // Define a flag de sincronização como verdadeira (1)
    sync_received = 1;
}

void logFinalStatus() {
    // Log status of all drones before freeing resources
    char statusMsg[128];
    writeInLog("INFO: Final status of drones:");
    for (int i = 0; i < droneNumber; i++) {
        const char *statusStr;
        if (drones[i].status == SAFE)
            statusStr = "SAFE";
        else if (drones[i].status == WARNING)
            statusStr = "WARNING";
        else
            statusStr = "UNVERIFIED";
        snprintf(statusMsg, sizeof(statusMsg), "- Drone %s is %s.", getDroneIdByIndex(i), statusStr);
        writeInLog(statusMsg);
    }
}

char* getDroneIdByIndex(int index) {
    if (drones == NULL || index < 0 || index >= droneNumber) return NULL;
    return drones[index].id;
}