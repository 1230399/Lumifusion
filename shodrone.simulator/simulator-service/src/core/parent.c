#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <unistd.h>
#include <time.h>
#include <signal.h>
#include "core.h"
#include <sys/wait.h>
#include "../utils/utils.h"

#define COLLISION_THRESHOLD 3

int collisionCount = 0;
int droneNumber;
void executeMovementScript(int droneI);
int checkCollision(int x, int y, int z, int droneId, int timestamp);
void handleCollisionSignal();

int initializeSimulation(int numDrones, int gridSize) {
    alocateSpace(gridSize);
    allocateDrones(numDrones);
    droneNumber = numDrones;

    signal(SIGUSR1, handleCollisionSignal);

    if (drones == NULL) {
        writeInLog("ERROR: Failed to allocate memory for drones.");
        perror("ERROR: Failed to allocate memory for drones.");
        exit(1);
    }

    for (int i = 0; i < droneNumber; i++) {
        int pipefd[2];
        if (pipe(pipefd) == -1) {
            writeInLog("ERROR: Failed to create pipe.");
            perror("ERROR: Failed to create pipe.");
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
        drones[i].pipe = pipefd;

        if (pid == 0) {
            close(drones[i].pipe[0]); // Close read end in child
            executeMovementScript(i);
            exit(0);
        } else { // Parent process
            close(drones[i].pipe[1]); // Close write end in parent
        }
    }

    for (int t = 0; t < 5; t++) { // 5 timestamps - test
        cleanGrid();

        for (int i = 0; i < droneNumber; i++) {
            char buffer[256];
            read(drones[i].pipe[0], buffer, sizeof(buffer));
            int x, y, z;
            long timestamp;
            sscanf(buffer, "%d %d %d %ld", &x, &y, &z, &timestamp);

            // Check for collisions before updating the drone's position
            if (checkCollision(x, y, z, i + 1, t) == 0) { // Use i+1 as drone ID
                drones[i].position.x = x;
                drones[i].position.y = y;
                drones[i].position.z = z;
                drones[i].position.timestamp = timestamp;

                // Update the space array to reflect the drone's position
                space[x][y][z] = i + 1;
            } else{
                char logMessage[256];
                snprintf(logMessage, sizeof(logMessage), "COLLISION: Drone %d at position (%d, %d, %d) at timestamp %ld.", i + 1, x, y, z, timestamp);
                writeInLog(logMessage);
                kill(drones[i].pid, SIGUSR1);
            }
        }

        // Print positions for debugging
        for (int i = 0; i < droneNumber; i++) {
            printf("Drone %d position: x=%d, y=%d, z=%d, timestamp=%ld\n", i + 1, drones[i].position.x, drones[i].position.y, drones[i].position.z, drones[i].position.timestamp);
        }
        printf("\n");
    }

    for (int i = 0; i < droneNumber; i++) {
        int status;
        waitpid(drones[i].pid, &status, 0);
    }

    freeDrones();
    freeSpace();
    writeInLog("INFO: Simulation Completed Successfully!");
    return 0;
}

void executeMovementScript(int droneI) {
    close(drones[droneI].pipe[0]);
    srand(time(NULL) + droneI);

    for (int t = 1; t <= 5; t++) { // Timestamps start from 1 and increment
        //cleanGrid();
        for(int v=1;v<=5;v++){
            /*
            int x = rand() % gridSize;
            int y = rand() % gridSize;
            int z = rand() % gridSize;
            */
            int x = t, y = t, z = t;
/*
            if (checkCollision(x, y, z, droneI, t) != 0) {
                kill(getppid(), SIGUSR1);
            }
            
            drones[droneI].position.x = x;
            drones[droneI].position.y = y;
            drones[droneI].position.z = z;
            drones[droneI].position.timestamp = t; // Incremented timestamp
*/
            char position[256];
            snprintf(position, sizeof(position), "%d %d %d %d", x, y, z, t);
            write(drones[droneI].pipe[1], position, strlen(position) + 1);

            sleep(1);
        }
    }
    close(drones[droneI].pipe[1]);
}

int checkCollision(int x, int y, int z, int droneId, int timestamp) {
    if (space[x][y][z] != 0 && space[x][y][z] != droneId) {
        int otherDroneId = space[x][y][z];
        char logMessage[256];
        snprintf(logMessage, sizeof(logMessage), "COLLISION: Drone %d collided with Drone %d at position (%d, %d, %d). Timestamp: %d.", droneId, otherDroneId, x, y, z, timestamp+1);
        writeInLog(logMessage);
        return otherDroneId; // Return the ID of the drone already in the position
    } else {
        space[x][y][z] = droneId; 
        return 0; // No collision
    }
}

void handleCollisionSignal() {
    collisionCount++;
    writeInLog("COLLISION: A collision was detected and logged.");

    if (collisionCount >= COLLISION_THRESHOLD) {
        writeInLog("ERROR: Collision threshold exceeded. Terminating simulation.");
        for (int i = 0; i < droneNumber; i++) {
            kill(drones[i].pid, SIGTERM);
        }
        freeDrones();
        freeSpace();
        exit(1);
    }
}