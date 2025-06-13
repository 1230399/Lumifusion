#include <stdio.h>
#include <stdlib.h>
#include "core.h"
#include "../utils/utils.h"

#include <time.h>

void writeGlobalInfo(char *reference, int numDrones, int grid, int collisionThreshold) {
    writeInLog("INFO: Global Information:");
    char buffer[100];

    snprintf(buffer, sizeof(buffer), "- Total number of drones: %d", numDrones);
    writeInLog(buffer);

    snprintf(buffer, sizeof(buffer), "- Threshold: %d", collisionThreshold);
    writeInLog(buffer);

    snprintf(buffer, sizeof(buffer), "- Grid size: %d*%d*%d", grid, grid, grid);
    writeInLog(buffer);
    
    snprintf(buffer, sizeof(buffer), "- Show reference: %s", reference);
    writeInLog(buffer);

    time_t now = time(NULL);
    struct tm *t = localtime(&now);

    strftime(buffer, sizeof(buffer), "- Simulation date and time: %Y-%m-%d %H:%M:%S\n", t);
    writeInLog(buffer);
}
