#ifndef CORE_H
#define CORE_H

#include <stdlib.h>
#include <stdio.h>
#include <stdlib.h>
#include <unistd.h>
#include <time.h>

typedef struct {
    int x, y, z;
    long timestamp;
} Position;

typedef struct {
    Position position;
    pid_t pid;
    int *pipe;
} Drone;

extern int ***space;
extern Drone *drones;

void alocateSpace(int gridSize);
void allocateDrones(int droneNumber);
void freeDrones();
void freeSpace();
int initializeSimulation(int droneNumber, int gridSize, int treshold);
void cleanGrid();
void writeGlobalInfo(int numDrones, int gridSize, int collisionThreshold);

#endif