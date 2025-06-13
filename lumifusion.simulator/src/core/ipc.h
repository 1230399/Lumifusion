#ifndef IPC_H
#define IPC_H

#include <pthread.h>
#include <semaphore.h>
#include <sys/types.h>
#include <sys/mman.h>
#include <fcntl.h>
#include <unistd.h>
#include <sys/stat.h>
#include "core.h"
#include "../utils/utils.h"

// Estrutura para posição do drone
typedef struct {
    int x, y, z;
    long timestamp;
    int status; // SAFE, WARNING, UNVERIFIED, etc
} shm_drone_t;

// Estrutura para evento de colisão
typedef struct {
    int drone1, drone2;
    int x, y, z;
    long timestamp;
} shm_collision_t;

// Estrutura partilhada global
typedef struct {
    // Dynamic arrays will be allocated after this structure
    int drone_count;
    char *refrence;
    int max_collisions;  // Maximum collisions based on drone count
    int collision_count;
    int processed_collisions;  // Track how many collisions have been processed/reported
    int grid_size;
    int finished;
    int simulation_started;  // Flag to indicate when collision detection should start
    int current_timestep;
    pthread_mutex_t mutex;
    pthread_cond_t cond_collision;
    pthread_cond_t cond_report;
    sem_t sem_timestep_start;  // Semáforo para início de cada timestep
    sem_t sem_timestep_end;    // Semáforo para fim de cada timestep
} shm_data_t;

// Funções auxiliares para criar/destroir memória partilhada e semáforos
int create_shared_memory(const char *name, char* referencia,  int drone_count, int max_collisions, int *fd, shm_data_t **ptr);
int destroy_shared_memory(const char *name, int fd, shm_data_t *ptr, size_t size);

// Funções auxiliares para acessar arrays dinâmicos
shm_drone_t* get_drones_array(shm_data_t *shm);
shm_collision_t* get_collisions_array(shm_data_t *shm);
size_t calculate_shm_size(int drone_count, int max_collisions);

// Funções para threads
void* collision_detection_thread(void* arg);
void* report_generation_thread(void* arg);

#endif
