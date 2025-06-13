#ifndef CORE_H
#define CORE_H

#include <stdlib.h>
#include <stdio.h>
#include <stdlib.h>
#include <unistd.h>
#include <time.h>
#include <sys/types.h>

typedef struct {
    int x, y, z;
    long timestamp;
} Position;

//typedef enum {
  //  SAFE,
    //UNVERIFIED,
    //WARNING
//} DroneStatus;

typedef struct {
    int index;
    char *id;                // String ID for the drone
    //DroneStatus status;
    Position position;
    pid_t pid;
} Drone;

extern int ***space;
extern Drone *drones;

void alocateSpace(int gridSize);
void allocateDrones(int droneNumber);
void freeDrones();
void freeSpace();
int initializeSimulation(char *reference, int droneNumber, int gridSize, int treshold, int maxTimesteps);
void cleanGrid();
void writeGlobalInfo(char * reference, int numDrones, int gridSize, int collisionThreshold);

#endif
