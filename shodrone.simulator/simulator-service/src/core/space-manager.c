#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include "core.h"
#include "../utils/utils.h"

int ***space;
int gridSize;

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
            memset(space[i][j], 0, gridSize * sizeof(int));
        }
    }
    writeInLog("INFO: 3D matrix successfully allocated.");
}

void freeSpace() {
    for (int i = 0; i < gridSize; i++) {
        for (int j = 0; j < gridSize; j++) {
            free(space[i][j]);
        }
        free(space[i]);
    }
    free(space);
    writeInLog("INFO: 3D matrix successfully freed.");
}