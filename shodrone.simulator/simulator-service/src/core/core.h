#ifndef CORE_H
#define CORE_H

#include <stdlib.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <unistd.h>
#include <time.h>


extern int ***space;
void alocateSpace(int gridSize);
void freeSpace();
int initializeSimulation(int droneNumber);

typedef struct {
    int x, y, z;
    time_t timestamp;
} Position;

typedef struct {
    Position position;
    pid_t pid; // Corrected type name from 'pit_t' to 'pid_t'
} Drone;


extern Drone *drones;


#endif