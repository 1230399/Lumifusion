#include <stdio.h>
#include <time.h>
#include <unistd.h>
#include <stdlib.h>
#include <string.h>
#include "utils.h"
#include "../core/core.h"

const char *fileN;

int get_num_drones_from_csv(const char *filename) {
    FILE *file = fopen(filename, "r");
    if (!file) return -1;

    char line[1024];
    int count = 0;

    // Ignorar o cabeçalho
    if (!fgets(line, sizeof(line), file)) {
        fclose(file);
        return -1;
    }

    while (fgets(line, sizeof(line), file)) {
        count++;
    }
    fclose(file);
    fileN = filename;
    //printf("Number of drones: %d\n", count);
    return count;
}

int get_max_coordinate_from_csv(const char *filename) {
    FILE *file = fopen(filename, "r");
    if (!file) return -1;

    char line[1024];
    int max_x = 0, max_y = 0, max_z = 0;

    if (!fgets(line, sizeof(line), file)) {
        fclose(file);
        return -1;
    }

    while (fgets(line, sizeof(line), file)) {
        char *token = strtok(line, ";"); // ID
        while ((token = strtok(NULL, ";")) != NULL) {
            int x, y, z;
            if (sscanf(token, "(%d,%d,%d)", &x, &y, &z) == 3) {
                if (x > max_x) max_x = x;
                if (y > max_y) max_y = y;
                if (z > max_z) max_z = z;
            }
        }
    }
    fclose(file);

    int max = max_x;
    if (max_y > max) max = max_y;
    if (max_z > max) max = max_z;
    fileN = filename;
    //printf("Max coordinates: %d\n", max+1);
    return max+1;
}

int get_max_timesteps_from_csv(const char *filename) {
    FILE *file = fopen(filename, "r");
    if (!file) return -1;

    char line[1024];
    int max_timesteps = 0;

    // Ignorar o cabeçalho
    if (!fgets(line, sizeof(line), file)) {
        fclose(file);
        return -1;
    }

    while (fgets(line, sizeof(line), file)) {
        int timesteps = 0;
        char *copy = strdup(line);
        char *token = strtok(copy, ";"); // ID
        while ((token = strtok(NULL, ";")) != NULL) {
            timesteps++;
        }
        if (timesteps > max_timesteps) max_timesteps = timesteps;
        free(copy);
    }
    fclose(file);
    //printf("Max timesteps: %d\n", max_timesteps);
    return max_timesteps;
}

char* get_drone_id_by_index_from_csv(int index) {
    FILE *file = fopen(fileN, "r");
    if (!file) return NULL;

    char line[1024];
    int current = 0;

    if (!fgets(line, sizeof(line), file)) {
        fclose(file);
        return NULL;
    }

    while (fgets(line, sizeof(line), file)) {
        if (current == index) {
            char *token = strtok(line, ";");
            if (token) {
                char *id = strdup(token);
                fclose(file);
                //printf("Drone ID: %s\n", id);
                return id;
            }
            break;
        }
        current++;
    }
    fclose(file);
    return NULL;
}

Position get_drone_position_by_index_and_timestep(int drone_index, int timestep) {
    Position pos = { -1, -1, -1, timestep};
    FILE *file = fopen(fileN, "r");
    if (!file) return pos;

    char line[1024];
    int current = 0;

    if (!fgets(line, sizeof(line), file)) {
        fclose(file);
        return pos;
    }

    while (fgets(line, sizeof(line), file)) {
        if (current == drone_index) {
            char *copy = strdup(line);
            char *token = strtok(copy, ";");
            int col = 0;
            while ((token = strtok(NULL, ";")) != NULL) {
                if (col == timestep) {
                    sscanf(token, "(%d,%d,%d)", &pos.x, &pos.y, &pos.z);
                    break;
                }
                col++;
            }
            free(copy);
            break;
        }
        current++;
    }
    //printf("Drone %d position at timestep %d: (%d, %d, %d)\n", drone_index, timestep, pos.x, pos.y, pos.z);
    return pos;
}

