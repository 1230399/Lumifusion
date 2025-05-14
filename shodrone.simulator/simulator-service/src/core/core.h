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

typedef enum {
    SAFE,
    UNVERIFIED,
    WARNING
} DroneStatus;

typedef struct {
    Position position;
    Position *history;
    int history_size;
    int history_capacity;
    DroneStatus status;
    pid_t pid;
    int p2c[2]; // pipe pai->filho
    int c2p[2]; // pipe filho->pai
} Drone;

extern int ***space;
extern Drone *drones;

void alocateSpace(int gridSize);
void allocateDrones(int droneNumber);
void freeDrones(int droneNumber);
void freeSpace();
int initializeSimulation(int droneNumber, int gridSize, int treshold);
void cleanGrid();
void writeGlobalInfo(int numDrones, int gridSize, int collisionThreshold);

#endif
