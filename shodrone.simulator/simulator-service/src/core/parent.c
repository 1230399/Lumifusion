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
void executeMovementScript(int droneI);
int checkCollision(int x, int y, int z, int droneId, int timestamp);
void handleCollisionSignal();
void logFinalStatus();

int initializeSimulation(int numDrones, int gridSize, int collisionThreshold) {
    writeGlobalInfo(numDrones, gridSize, collisionThreshold);
    // Alocações de espaço e inicialização para a grid e os drones
    alocateSpace(gridSize);
    allocateDrones(numDrones);
    droneNumber = numDrones;
    treshold = collisionThreshold;

    // Configuração do sinal para lidar com colisões
    struct sigaction sa;
    sa.sa_handler = handleCollisionSignal;
    sigemptyset(&sa.sa_mask);
    sa.sa_flags = 0;
    sigaction(SIGUSR1, &sa, NULL);

    if (drones == NULL) {
        writeInLog("ERROR: Failed to allocate memory for drones.");
        perror("ERROR: Failed to allocate memory for drones.");
        exit(1);
    }

    for (int i = 0; i < droneNumber; i++) {
        int p2c[2], c2p[2];
        if (pipe(p2c) == -1 || pipe(c2p) == -1) {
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
        // pai para o filho - sinal de continuar
        drones[i].p2c[0] = p2c[0];
        drones[i].p2c[1] = p2c[1];
        // filho para o pai - posições
        drones[i].c2p[0] = c2p[0];
        drones[i].c2p[1] = c2p[1];

        if (pid == 0) {
            // FILHO: fecha escrita do pai->filho e leitura do filho->pai
            close(p2c[1]);
            close(c2p[0]);
            executeMovementScript(i);
            exit(0);
        } else {
            // PAI: fecha leitura do pai->filho e escrita do filho->pai
            close(p2c[0]);
            close(c2p[1]);
        }
    }

    for (int t = 0; t < 5; t++) {
        // faz reset da grid
        cleanGrid();
        for (int i = 0; i < droneNumber; i++) {
            char buffer[256];
            read(drones[i].c2p[0], buffer, sizeof(buffer));
            int x, y, z;
            long timestamp;
            sscanf(buffer, "%d %d %d %ld", &x, &y, &z, &timestamp);

            if (checkCollision(x, y, z, i + 1, timestamp) == 0) { // indexação do drone começa em 1
                drones[i].position.x = x;
                drones[i].position.y = y;
                drones[i].position.z = z;
                drones[i].position.timestamp = timestamp;
                space[x][y][z] = i + 1;

                // Add historical position
				if (drones[i].history_size >= drones[i].history_capacity) {
                    drones[i].history_capacity *= 2;
                    drones[i].history = realloc(drones[i].history, drones[i].history_capacity * sizeof(Position));

                if (!drones[i].history) {
						perror("Failed to expand drone history");
						exit(1);
				    }
				}
				drones[i].history[drones[i].history_size++] = drones[i].position;



            } else {
                kill(drones[i].pid, SIGUSR1);
                collisionCount++;

                // Add historical position
				if (drones[i].history_size >= drones[i].history_capacity) {
                    drones[i].history_capacity *= 2;
                    drones[i].history = realloc(drones[i].history, drones[i].history_capacity * sizeof(Position));

                if (!drones[i].history) {
						perror("Failed to expand drone history");
						exit(1);
				    }
				}
				drones[i].history[drones[i].history_size++] = drones[i].position;

					if (collisionCount >= treshold) {
                    writeInLog("ERROR: Collision threshold exceeded. Terminating simulation.");
                    for (int j = 0; j < droneNumber; j++) {
                        kill(drones[j].pid, SIGTERM);
                    }
                    logFinalStatus();
                    freeDrones(droneNumber);
                    freeSpace();
                    char resultMessage[100];
                    snprintf(resultMessage, sizeof(resultMessage), "SIMULATION-RESULT: Failed (threshold exceeded) with %d collisions.", collisionCount);
                    writeInLog(resultMessage);
                    exit(1);
                }
            }
            /*
            char logMessage[256];
            snprintf(logMessage, sizeof(logMessage), "POSITION: Drone %d is at position (%d, %d, %d) at timestamp %ld.", i + 1, drones[i].position.x, drones[i].position.y, drones[i].position.z, drones[i].position.timestamp);
            writeInLog(logMessage);*/
        }
        // Sincroniza os drones para o próximo timestamp
        for (int i = 0; i < droneNumber; i++) {
            write(drones[i].p2c[1], "SYNC", 5);
        }
    }

    // Espera todos os drones terminarem
    for (int i = 0; i < droneNumber; i++) {
        int status;
        waitpid(drones[i].pid, &status, 0);
    }

    // Verifica se algum drone terminou com estado UNVERIFIED e atualiza para SAFE
    for (int i = 0; i < droneNumber; i++) {
        if (drones[i].status == UNVERIFIED) {
            drones[i].status = SAFE;
        }
    }

    logFinalStatus(); // Loga o status final dos drones

    // Libera os recursos alocados
    freeDrones(droneNumber);
    freeSpace();
    writeInLog("INFO: Simulation Completed Successfully!");

    char resultMessage[100];
    snprintf(resultMessage, sizeof(resultMessage), "SIMULATION-RESULT: Passed with %d collisions.", collisionCount);
    writeInLog(resultMessage);

    return 0;
}

void executeMovementScript(int droneI) {
    srand(time(NULL) + droneI);
    for (long t = 0; t <5; t++) { // para testes, 5 iterações -- ver com o prof
        //int x = (int)t, y = (int)t, z = (int)t;
        int x = droneI, y = droneI, z = 8;

        char position[256];
        snprintf(position, sizeof(position), "%d %d %d %ld", x, y, z, t);
        write(drones[droneI].c2p[1], position, strlen(position) + 1);

        char syncBuffer[5];
        read(drones[droneI].p2c[0], syncBuffer, sizeof(syncBuffer));
    }
    // Fecha os pipes antes de terminar o processo
    close(drones[droneI].c2p[1]);
    close(drones[droneI].p2c[0]);
}

int checkCollision(int x, int y, int z, int droneId, int timestamp) {
    // Se houver um drone naquele local, e se não for o mesmo drone, registra a colisão
    if (space[x][y][z] != 0 && space[x][y][z] != droneId) {
        int otherDroneId = space[x][y][z];
        char logMessage[256];
        snprintf(logMessage, sizeof(logMessage), "COLLISION: Drone %d collided with Drone %d at position (%d, %d, %d). Timestamp: %d.", droneId, otherDroneId, x, y, z, timestamp);
        writeInLog(logMessage);
        // Imprime erro a vermelho no terminal
        fprintf(stderr, "\033[1;31m%s\033[0m\n", logMessage);

        // Set status of both drones to WARNING
        if (droneId > 0 && droneId <= droneNumber) {
            drones[droneId - 1].status = WARNING;
        }
        if (otherDroneId > 0 && otherDroneId <= droneNumber) {
            drones[otherDroneId - 1].status = WARNING;
        }

        return 1; // Retorna flag 1 - há colisão
    } else {
        space[x][y][z] = droneId;
        return 0; // Sem colisão
    }
}

void handleCollisionSignal() {
    // Block all signals except SIGUSR1 while handling
    sigset_t block_mask, old_mask;
    sigfillset(&block_mask);
    sigdelset(&block_mask, SIGUSR1); // Allow SIGUSR1 itself

    sigprocmask(SIG_SETMASK, &block_mask, &old_mask);

    // NÃO incrementar collisionCount nem terminar simulação.
    // DÚVIDA: O que fazer?

    sigprocmask(SIG_SETMASK, &old_mask, NULL);
}

void logFinalStatus(){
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
        snprintf(statusMsg, sizeof(statusMsg), "- Drone %d is %s.", i + 1, statusStr);
        writeInLog(statusMsg);
    }
}

/*
Falta implementar o mecanismo de leitura dos scripts - esperando a resposta do prof.
*/
