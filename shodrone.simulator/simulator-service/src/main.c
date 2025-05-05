#include <stdio.h>
#include <stdlib.h>
#include "micro-services.h"

int main(int argc, char *argv[]) {
    // Initialize the program and handle command-line arguments
    flushFile();
    
    if (argc < 4) {
        writeInLog("ERROR: provide the number of drones, the grid size and the treshold as arguments!");
        return 1;
    }
    
    int droneNumber = atoi(argv[1]);
    int gridSize = atoi(argv[2]);
    int treshold = atoi(argv[3]);

    if (droneNumber <= 0) {
        writeInLog("ERROR: the number of drones must be a positive integer!");
        return 1;
    }
    
    if (gridSize <= 0) {
        writeInLog("ERROR: the grid size must be a positive integer!");
        return 1;
    }

    if (treshold <= 0) {
        writeInLog("ERROR: the treshold must be a positive integer!");
        return 1;
    }
    
    if (initializeSimulation(droneNumber, gridSize, treshold) ) {
        writeInLog("ERROR: was not able to run the simulation");
        return 1;
    }

    return 0;
}