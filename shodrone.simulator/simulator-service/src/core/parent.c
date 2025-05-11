#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <unistd.h>
#include <time.h>
#include <signal.h>
#include "core.h"
#include <sys/wait.h>
#include "../utils/utils.h"

int collisionCount = 0;
int droneNumber;
int treshold;
void executeMovementScript(int droneI);
int checkCollision(int x, int y, int z, int droneId, int timestamp);
void handleCollisionSignal();

int initializeSimulation(int numDrones, int gridSize, int collisionThreshold) {
    writeGlobalInfo(numDrones, gridSize, collisionThreshold);
    // Alocações de espaço e inicialização para a grid e os drones
    alocateSpace(gridSize);
    allocateDrones(numDrones);
    droneNumber = numDrones;
    treshold = collisionThreshold;

    // Configuração do sinal para lidar com colisões
    signal(SIGUSR1, handleCollisionSignal);

    if (drones == NULL) {
        writeInLog("ERROR: Failed to allocate memory for drones.");
        perror("ERROR: Failed to allocate memory for drones.");
        exit(1);
    }

    for (int i = 0; i < droneNumber; i++) {
        // Abre um pipe para cada drone (pai-filho)
        int pipefd[2];
        if (pipe(pipefd) == -1) {
            writeInLog("ERROR: Failed to create pipe.");
            perror("ERROR: Failed to create pipe.");
            free(drones);
            exit(1);
        }

        // Fork para criar o processo do drone
        pid_t pid = fork();
        if (pid == -1) {
            writeInLog("ERROR: The system was not able to create the drone process.");
            perror("ERROR: The system was not able to create the drone process.");
            free(drones);
            exit(1);
        }

        // Guarda o PID e o pipe do drone no struct Drone
        drones[i].pid = pid;
        drones[i].pipe = pipefd;

        if (pid == 0) {
            close(drones[i].pipe[0]); // Facha a leitura do pipe no filho
            executeMovementScript(i); // Executa o script de movimento do drone
            exit(0);
        } else { // Pai apenas
            close(drones[i].pipe[1]); // Fecha a escrita do pipe no pai
        }
    }

    for (int t = 0; t < 5; t++) { // 5 timestamps - test
        cleanGrid(); // Limpa a grid a cada timestamp

        char logMessage[256];

        for (int i = 0; i < droneNumber; i++) {
            char buffer[256];
            read(drones[i].pipe[0], buffer, sizeof(buffer));
            int x, y, z;
            long timestamp;
            sscanf(buffer, "%d %d %d %ld", &x, &y, &z, &timestamp);

            // Veriffica a colisão antes de atualizar a posição do drone
            if (checkCollision(x, y, z, i + 1, t) == 0) { // Indexação do drone é i+1 (começa em 1)
                drones[i].position.x = x;
                drones[i].position.y = y;
                drones[i].position.z = z;
                drones[i].position.timestamp = timestamp;

                // Faz a atualização da posição do drone na grid
                space[x][y][z] = i + 1;
            } else {
                // Se houver colisão, envia um sinal para o drone correspondente
                kill(drones[i].pid, SIGUSR1);
            }

            snprintf(logMessage, sizeof(logMessage), "POSITION: Drone %d is at position (%d, %d, %d) at timestamp %d.", 
                 i + 1, drones[i].position.x, drones[i].position.y, drones[i].position.z, t);
            writeInLog(logMessage); // escreve o status no log - isto não será info a mais? retiramos?
        }

        // Sincroniza os drones para o próximo timestamp (só avança quando todos terminarem o timestamp atual)
        for (int i = 0; i < droneNumber; i++) {
            write(drones[i].pipe[1], "SYNC", 5);
        }
    }

    // Espera todos os drones terminarem
    for (int i = 0; i < droneNumber; i++) {
        int status;
        waitpid(drones[i].pid, &status, 0);
    }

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
    close(drones[droneI].pipe[0]);
    srand(time(NULL) + droneI);

    for (int t = 1; t <= 5; t++) { // Timestamps start from 1 and increment
        for (int v = 1; v <= 5; v++) {
            //int x = rand() % gridSize;
            //int y = rand() % gridSize;
            //int z = rand() % gridSize;
            int x=t, y=t, z =t;

            char position[256];
            snprintf(position, sizeof(position), "%d %d %d %d", x, y, z, t);
            write(drones[droneI].pipe[1], position, strlen(position) + 1);

            // Aguarda o sinal de sincronização do pai
            char syncBuffer[5];
            read(drones[droneI].pipe[0], syncBuffer, sizeof(syncBuffer));
        }
    }
    // Fecha o pipe de escrita antes de terminar o processo
    close(drones[droneI].pipe[1]);
}

int checkCollision(int x, int y, int z, int droneId, int timestamp) {
    // Se houver um drone naquele local, e se não for o mesmo drone, registra a colisão
    if (space[x][y][z] != 0 && space[x][y][z] != droneId) {
        int otherDroneId = space[x][y][z];
        char logMessage[256];
        snprintf(logMessage, sizeof(logMessage), "COLLISION: Drone %d collided with Drone %d at position (%d, %d, %d). Timestamp: %d.", droneId, otherDroneId, x, y, z, timestamp);
        writeInLog(logMessage);

        handleCollisionSignal();
        return otherDroneId; // Retorna o ID do outro drone envolvido na colisão
    } else {
        space[x][y][z] = droneId;
        return 0; // Sem colisão
    }
}

void handleCollisionSignal() {
    collisionCount++;

    if (collisionCount >= treshold) {
        writeInLog("ERROR: Collision threshold exceeded. Terminating simulation.");
        
        for (int i = 0; i < droneNumber; i++) {
            kill(drones[i].pid, SIGTERM);
        }
        freeDrones();
        freeSpace();
        char resultMessage[100];
        snprintf(resultMessage, sizeof(resultMessage), "SIMULATION-RESULT: Failed (threshold exceeded) with %d collisions.", collisionCount);
        writeInLog(resultMessage);
        exit(1);
    }
}

/*
Problemas: Estamos a fazer o handle do sinal vezes no mesmo momento. linhas 157, 149, 80, 90... mas só assum que funciona...
Falta implementar o mecanismo de leitura dos scripts - esperando a resposta do prof.
Descobrir novo sítio onde emprimir as posições dos drones a serem analisados (status).
*/