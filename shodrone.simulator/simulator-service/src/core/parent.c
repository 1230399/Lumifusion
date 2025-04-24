#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <unistd.h>
#include <time.h>
#include "core.h"
#include "../utils/utils.h"

Drone *drones;

void executeMovementScript(int droneI, int pipefd[2]);

int initializeSimulation(int droneNumber) {
    drones = (Drone *)malloc(droneNumber * sizeof(Drone));
    if (drones == NULL) {
        writeInLog("ERROR: Failed to allocate memory for drones");
        perror("ERROR: Failed to allocate memory for drones");
        exit(1);
    }

    for (int i = 0; i < droneNumber; i++) {
        int pipefd[2];
        if (pipe(pipefd) == -1) {
            writeInLog("ERROR: Failed to create pipe");
            perror("ERROR: Failed to create pipe");
            free(drones);
            exit(1);
        }

        pid_t pid = fork();
        if (pid == -1) {
            writeInLog("ERROR: The system was not able to create the drone process");
            perror("ERROR: The system was not able to create the drone process");
            free(drones);
            exit(1);
        }

        drones[i].pid = pid;
        if (pid == 0) { // Child process
            close(pipefd[0]); // Close read end in child
            executeMovementScript(i + 1, pipefd);
            exit(0);
        } else { // Parent process
            close(pipefd[1]); // Close write end in parent
        }
    }

    // Simulate receiving positions from drones
   // for (int i = 0; i < droneNumber; i++) {
     //   char buffer[256];
    //    read(drones[i].pipefd[0], buffer, sizeof(buffer));
       // printf("Drone %d position: %s\n", i + 1, buffer);
    //}

    free(drones);
    writeInLog("INFO: Simulation Completed Successufully");

    return 0;
}

void executeMovementScript(int droneI, int pipefd[2]) {
    close(pipefd[0]); // Close read end in child

    srand(time(NULL) + droneI); // Seed random number generator
    for (int t = 0; t < 5; t++) { // Simulate 5 timestamps
        int x = rand() % 100;
        int y = rand() % 100;
        int z = rand() % 100;

        char position[256];
        snprintf(position, sizeof(position), "Timestamp %d: x=%d, y=%d, z=%d\n", t, x, y, z);
        write(pipefd[1], position, strlen(position) + 1);

        sleep(1); // Simulate time passing
    }

    close(pipefd[1]); // Close write end
}