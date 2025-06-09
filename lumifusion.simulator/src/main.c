#include <stdio.h>
#include <stdlib.h>
#include "micro-services.h"

int main(int argc, char *argv[]) {
    // Initialize the program and handle command-line arguments
    flushFile();
    
    if (argc < 3) {
        writeInLog("ERROR: provide the CSV file and the threshold as arguments!");
        return 1;
    }
    
    char *csvFile = argv[1];
    int treshold = atoi(argv[2]);

    if (treshold <= 0) {
        writeInLog("ERROR: the threshold must be a positive integer!");
        return 1;
    }

    int droneNumber = get_num_drones_from_csv(csvFile);
    if (droneNumber <= 0) {
        writeInLog("ERROR: the CSV file is empty or invalid!");
        return 1;
    }
    int gridSize = get_max_coordinate_from_csv(csvFile);
    //printf("Grid size: %d\n", gridSize);
    if (gridSize <= 0) {
        writeInLog("ERROR: the CSV file is empty or invalid!");
        return 1;
    }
    int maxTimesteps = get_max_timesteps_from_csv(csvFile);
    if (maxTimesteps <= 0) {
        writeInLog("ERROR: the CSV file is empty or invalid!");
        return 1;
    }
    
    if (initializeSimulation(droneNumber, gridSize, treshold, maxTimesteps)) {
        writeInLog("ERROR: was not able to run the simulation");
        return 1;
    }

    return 0;
}
