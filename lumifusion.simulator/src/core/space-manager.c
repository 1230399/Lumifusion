#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include "core.h"
#include "../utils/utils.h"

int ***space;
int gridSize;
Drone *drones;

void alocateSpace(int size) {
    gridSize = size;
    space = (int ***)malloc(gridSize * sizeof(int **));
    if (space == NULL) {
        writeInLog("ERROR: failed to allocate memory for the 3D space (level 1).");
        exit(1);
    }
    
    for (int i = 0; i < gridSize; i++) {
        space[i] = (int **)malloc(gridSize * sizeof(int *));
        if (space[i] == NULL) {
            writeInLog("ERROR: failed to allocate memory for the 3D space (level 2).");
            exit(1);
        }
        
        for (int j = 0; j < gridSize; j++) {
            space[i][j] = (int *)malloc(gridSize * sizeof(int));
            if (space[i][j] == NULL) {
                writeInLog("ERROR: failed to allocate memory for the 3D space (level 3).");
                exit(1);
            }
            memset(space[i][j], -1, gridSize * sizeof(int));
        }
    }
    //writeInLog("INFO: 3D matrix successfully allocated.");
}

void freeSpace() {
    for (int i = 0; i < gridSize; i++) {
        for (int j = 0; j < gridSize; j++) {
            free(space[i][j]);
        }
        free(space[i]);
    }
    free(space);
    //writeInLog("INFO: 3D matrix successfully freed.");
}

void allocateDrones(int droneNumber) {
    drones = (Drone *)malloc(droneNumber * sizeof(Drone));
    if (drones == NULL) {
        writeInLog("ERROR: failed to allocate memory for drones.");
        exit(1);
    }

    for (int i = 0; i < droneNumber; i++) {
        drones[i].index = i;
        drones[i].id = get_drone_id_by_index_from_csv(i);
        //drones[i].status = UNVERIFIED;
    }

    //writeInLog("INFO: Drones successfully allocated.");
}

void freeDrones() {
    free(drones);
    //writeInLog("\nINFO: Drones successfully freed.");
}

void cleanGrid() {
    for (int i = 0; i < gridSize; i++) {
        for (int j = 0; j < gridSize; j++) {
            for (int k = 0; k < gridSize; k++) {
                space[i][j][k] = -1;
            }
        }
    }
}
