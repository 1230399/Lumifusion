#include <stdio.h>
#include <stdlib.h>
#include "micro-services.h"

int main(int argc, char *argv[]) {
    // Initialize the program and handle command-line arguments
    flushFile();
    
    if (argc < 3) {
        writeInLog("ERROR: provide the number of drones and the grid size as arguments!");
        return 1;
    }
    
    int droneNumber = atoi(argv[1]);
    int gridSize = atoi(argv[2]);

    alocateSpace(gridSize);
    if (droneNumber <= 0) {
        writeInLog("ERROR: the number of drones must be a positive integer!");
        return 1;
    }
    
    if (gridSize <= 0) {
        writeInLog("ERROR: the grid size must be a positive integer!");
        return 1;
    }
    
    char buffer[256];
    snprintf(buffer, sizeof(buffer), "Número de drones recebido: %d", droneNumber);
    writeInLog(buffer);

    snprintf(buffer, sizeof(buffer), "Grid recebido: %d", gridSize);
    writeInLog(buffer);

    freeSpace();
    return 0;
}