#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <unistd.h>
#include <time.h>
#include <signal.h>
#include "core.h"
#include <sys/wait.h>
#include "../utils/utils.h"
#include <bits/types/sigset_t.h>
#include <asm-generic/signal-defs.h>
#include "ipc.h"

volatile sig_atomic_t sync_received = 0;

void executeMovementScript(int droneI, int timesteps, const char *shm_name);
//int checkCollision(int x, int y, int z, int droneId, int timestamp, int droneNumber, int gridSize);
void handleCollisionSignal();
void logFinalStatus();
char* getDroneIdByIndex(int index, int droneNumber);

int initializeSimulation(int numDrones, int gridSize, int collisionThreshold, int maxTimesteps) {
    int collisionCount = 0;
    int droneNumber = numDrones;
    int treshold = collisionThreshold;
    int timesteps = maxTimesteps;

    // --- NOVO: Criar memória partilhada ---
    int shm_fd;
    shm_data_t *shm_ptr;    const char *shm_name = "/lumifusion_shm";
      if (create_shared_memory(shm_name, droneNumber, &shm_fd, &shm_ptr) != 0) {
        writeInLog("ERROR: Failed to create shared memory region.");
        return 1;
    }
    writeInLog("INFO: Shared memory created successfully.");
    
    // Calculate the actual shared memory size for cleanup
    size_t shm_size = calculate_shm_size(droneNumber);
    
    shm_ptr->grid_size = gridSize;
    shm_ptr->collision_count = 0;
    shm_ptr->processed_collisions = 0;
    shm_ptr->finished = 0;
    writeInLog("INFO: Shared memory initialized.");    // --- NOVO: Thread setup (no threads needed for synchronous collision detection) ---
    
    // Collision detection is now done synchronously in the main loop
    /*
    if (pthread_create(&collision_thread, NULL, collision_detection_thread, shm_ptr) != 0) {
        writeInLog("ERROR: Failed to create collision detection thread.");
        destroy_shared_memory(shm_name, shm_fd, shm_ptr, shm_size);
        return 1;
    }
    writeInLog("INFO: Collision detection thread created.");
    */    // No threads needed since collision detection is now synchronous
    //writeInLog("INFO: Thread initialization skipped - using synchronous collision detection.");

    writeGlobalInfo(numDrones, gridSize, collisionThreshold);
    // Alocações de espaço e inicialização para a grid e os drones
    alocateSpace(gridSize);
    allocateDrones(numDrones);

    // Configuração do sinal para lidar com colisões
    struct sigaction sa;
    sa.sa_handler = handleCollisionSignal;
    sigemptyset(&sa.sa_mask);
    sa.sa_flags = 0;
    sigaction(SIGUSR1, &sa, NULL);

    if (drones == NULL) {
        writeInLog("ERROR: Failed to allocate memory for drones.");
        perror("ERROR: Failed to allocate memory for drones.");
        exit(1);
    }    // Criar processos para cada drone
    for (int i = 0; i < droneNumber; i++) {
        pid_t pid = fork();        if (pid == -1) {
            writeInLog("ERROR: The system was not able to create the drone process.");
            perror("ERROR: The system was not able to create the drone process.");
            destroy_shared_memory(shm_name, shm_fd, shm_ptr, shm_size);
            free(drones);
            exit(1);
        }

        drones[i].pid = pid;if (pid == 0) {
            // FILHO: passa nome da memória partilhada para o processo drone
            executeMovementScript(i, timesteps, shm_name);
            exit(0);
        }
    }    // --- NOVO: Ciclo principal usando memória partilhada e semáforos ---
    writeInLog("INFO: Starting main simulation loop.");
    
    // Set flag to indicate collision detection should start
    pthread_mutex_lock(&shm_ptr->mutex);
    shm_ptr->simulation_started = 1;
    pthread_mutex_unlock(&shm_ptr->mutex);
    
    for (int t = 0; t < timesteps; t++) {
        // faz reset da grid
        cleanGrid();
        
        //char timestepMsg[100];
        //snprintf(timestepMsg, sizeof(timestepMsg), "INFO: Processing timestep %d/%d", t+1, timesteps);
        //writeInLog(timestepMsg);
        
        // Atualizar timestep atual na memória partilhada
        pthread_mutex_lock(&shm_ptr->mutex);
        shm_ptr->current_timestep = t;
        pthread_mutex_unlock(&shm_ptr->mutex);
        
        // Sinalizar início do timestep para todos os drones
        //writeInLog("INFO: Signaling timestep start to all drones.");
        for (int i = 0; i < droneNumber; i++) {
            sem_post(&shm_ptr->sem_timestep_start);
        }
        
        // Aguardar que todos os drones atualizem suas posições
        writeInLog("INFO: Waiting for all drones to update positions.");
        for (int i = 0; i < droneNumber; i++) {
            sem_wait(&shm_ptr->sem_timestep_end);
        }
          // Processar posições dos drones na memória partilhada
        pthread_mutex_lock(&shm_ptr->mutex);
        shm_drone_t *drones_array = get_drones_array(shm_ptr);
        for (int i = 0; i < droneNumber; i++) {
            shm_drone_t *drone = &drones_array[i];
            
            // Converter coordenadas reais para índices da grid
            int xi = drone->x + (gridSize / 2);
            int yi = drone->y + (gridSize / 2);
            int zi = drone->z + (gridSize / 2);
            
            // Atualizar drone local com dados da memória partilhada
            drones[i].position.x = drone->x;
            drones[i].position.y = drone->y;
            drones[i].position.z = drone->z;
            drones[i].position.timestamp = drone->timestamp;
            
            // Verifica se os índices estão dentro dos limites da grid
            if (xi >= 0 && xi < gridSize && yi >= 0 && yi < gridSize && zi >= 0 && zi < gridSize) {
                // Atualizar posição na grid (a deteção de colisão é feita pela thread)
                space[xi][yi][zi] = i;
            } else {
                char outOfBoundsMsg[128];
                snprintf(outOfBoundsMsg, sizeof(outOfBoundsMsg), 
                        "WARNING: Drone %s tried to move out of bounds to (%d, %d, %d) [grid index: %d, %d, %d].", 
                        getDroneIdByIndex(i, droneNumber), drone->x, drone->y, drone->z, xi, yi, zi);
                writeInLog(outOfBoundsMsg);
                drones[i].status = WARNING;
                drone->status = WARNING;
            }        }
        
        // Now check for collisions after all drones have moved
        // drones_array is already declared above
        shm_collision_t *collisions_array = get_collisions_array(shm_ptr);
        
        // Check for collisions between all drone pairs for this timestep
        for (int i = 0; i < droneNumber; i++) {
            for (int j = i + 1; j < droneNumber; j++) {
                shm_drone_t *drone1 = &drones_array[i];
                shm_drone_t *drone2 = &drones_array[j];
                
                // Check if drones are at the same position
                if (drone1->x == drone2->x && 
                    drone1->y == drone2->y && 
                    drone1->z == drone2->z &&
                    drone1->timestamp == drone2->timestamp) {
                    
                    // Check if this collision was already recorded for this timestep
                    int collision_exists = 0;
                    for (int k = 0; k < shm_ptr->collision_count; k++) {
                        if (((collisions_array[k].drone1 == i && collisions_array[k].drone2 == j) ||
                             (collisions_array[k].drone1 == j && collisions_array[k].drone2 == i)) &&
                            collisions_array[k].timestamp == drone1->timestamp) {
                            collision_exists = 1;
                            break;
                        }
                    }
                    
                    if (!collision_exists && shm_ptr->collision_count < shm_ptr->max_collisions) {
                        collisions_array[shm_ptr->collision_count].drone1 = i;
                        collisions_array[shm_ptr->collision_count].drone2 = j;
                        collisions_array[shm_ptr->collision_count].x = drone1->x;
                        collisions_array[shm_ptr->collision_count].y = drone1->y;
                        collisions_array[shm_ptr->collision_count].z = drone1->z;
                        collisions_array[shm_ptr->collision_count].timestamp = drone1->timestamp;
                        shm_ptr->collision_count++;

                        kill(drones[i].pid, SIGUSR1);
                        kill(drones[j].pid, SIGUSR1);
                        
                        // Log collision immediately
                        char collisionMsg[200];
                        snprintf(collisionMsg, sizeof(collisionMsg), 
                                "COLLISION DETECTED: Drone %s collided with Drone %s at (%d,%d,%d) at timestamp %ld",
                                getDroneIdByIndex(i, droneNumber), getDroneIdByIndex(j, droneNumber),
                               drone1->x, drone1->y, drone1->z, drone1->timestamp);
                        writeInLog(collisionMsg);
                        
                        // Also print to stdout
                        fprintf(stderr, "\033[1;31m%s\033[0m\n", collisionMsg);
                        
                        // Update drone statuses
                        drones[i].status = WARNING;
                        drones[j].status = WARNING;
                        drone1->status = WARNING;
                        drone2->status = WARNING;
                    }
                }
            }
        }
          // Verificar se threshold foi excedido
        if (shm_ptr->collision_count >= treshold) {
            writeInLog("ERROR: Collision threshold exceeded. Terminating simulation.");
            
            // Store collision count before cleaning up
            int final_collision_count = shm_ptr->collision_count;
            shm_ptr->finished = 1;
            pthread_mutex_unlock(&shm_ptr->mutex);
              // Terminar processos dos drones
            for (int j = 0; j < droneNumber; j++) {
                kill(drones[j].pid, SIGTERM);
            }
              // Wait for all drone processes to terminate
            for (int j = 0; j < droneNumber; j++) {
                int status;
                waitpid(drones[j].pid, &status, 0);
                char droneMsg[100];
                snprintf(droneMsg, sizeof(droneMsg), "INFO: Drone %d process terminated due to threshold exceeded.", j);
                writeInLog(droneMsg);
            }
            
            // No threads to join since we're using synchronous collision detection
            
            logFinalStatus(droneNumber);
            freeDrones();
            freeSpace();
            destroy_shared_memory(shm_name, shm_fd, shm_ptr, shm_size);
            
            char resultMessage[100];
            snprintf(resultMessage, sizeof(resultMessage), 
                    "SIMULATION-RESULT: Failed (threshold exceeded) with %d collisions.", 
                    final_collision_count);
            writeInLog(resultMessage);
            return 1;
        }
        
        pthread_mutex_unlock(&shm_ptr->mutex);
    }    // --- NOVO: Finalizar simulação ---
    //writeInLog("INFO: Main simulation loop completed. Starting cleanup.");    
    pthread_mutex_lock(&shm_ptr->mutex);
    shm_ptr->finished = 1;
    pthread_mutex_unlock(&shm_ptr->mutex);
    //writeInLog("INFO: No threads to terminate - using synchronous collision detection.");

    //writeInLog("INFO: Waiting for drone processes to terminate.");
    // Espera todos os drones terminarem
    for (int i = 0; i < droneNumber; i++) {
        int status;
        waitpid(drones[i].pid, &status, 0);
        //char droneMsg[100];
        //snprintf(droneMsg, sizeof(droneMsg), "INFO: Drone %d process terminated.", i);
        //writeInLog(droneMsg);
    }    // Atualizar status dos drones da memória partilhada
    pthread_mutex_lock(&shm_ptr->mutex);
    shm_drone_t *drones_array = get_drones_array(shm_ptr);
    for (int i = 0; i < droneNumber; i++) {
        if (drones[i].status == UNVERIFIED) {
            drones[i].status = SAFE;
            drones_array[i].status = SAFE;
        }
    }
    collisionCount = shm_ptr->collision_count;
    pthread_mutex_unlock(&shm_ptr->mutex);
      logFinalStatus(droneNumber);
    freeDrones();
    freeSpace();
    destroy_shared_memory(shm_name, shm_fd, shm_ptr, shm_size);
    
    writeInLog("INFO: Simulation Completed Successfully!");

    char resultMessage[100];
    snprintf(resultMessage, sizeof(resultMessage), "SIMULATION-RESULT: Passed with %d collisions.", collisionCount);
    writeInLog(resultMessage);

    return 0;
}

void executeMovementScript(int droneI, int timesteps, const char *shm_name) {
    // Conectar à memória partilhada
    int shm_fd = shm_open(shm_name, O_RDWR, 0666);
    if (shm_fd < 0) {
        perror("shm_open in drone process");
        exit(1);
    }
    
    // First map only the base structure to get drone_count
    shm_data_t *shm_base = mmap(NULL, sizeof(shm_data_t), PROT_READ | PROT_WRITE, MAP_SHARED, shm_fd, 0);
    if (shm_base == MAP_FAILED) {
        perror("mmap base in drone process");
        close(shm_fd);
        exit(1);
    }
    
    // Get the actual size and remap with correct size
    size_t shm_size = calculate_shm_size(shm_base->drone_count);
    munmap(shm_base, sizeof(shm_data_t));
    
    shm_data_t *shm = mmap(NULL, shm_size, PROT_READ | PROT_WRITE, MAP_SHARED, shm_fd, 0);
    if (shm == MAP_FAILED) {
        perror("mmap full in drone process");
        close(shm_fd);
        exit(1);
    }

    char debugMsg[100];
    snprintf(debugMsg, sizeof(debugMsg), "INFO: Drone %d started with %d timesteps.", droneI, timesteps);
    writeInLog(debugMsg);

    for (long t = 0; t < timesteps; t++) {
        // Aguardar sinal para começar timestep
        sem_wait(&shm->sem_timestep_start);
        
        snprintf(debugMsg, sizeof(debugMsg), "INFO: Drone %d processing timestep %ld.", droneI, t);
        writeInLog(debugMsg);
        
        // Obter posição do drone para este timestep
        Position pos = get_drone_position_by_index_and_timestep(droneI, t);
          // Atualizar posição na memória partilhada
        pthread_mutex_lock(&shm->mutex);
        shm_drone_t *drones_array = get_drones_array(shm);
        drones_array[droneI].x = pos.x;
        drones_array[droneI].y = pos.y;
        drones_array[droneI].z = pos.z;
        drones_array[droneI].timestamp = t;
        pthread_mutex_unlock(&shm->mutex);
        
        snprintf(debugMsg, sizeof(debugMsg), "INFO: Drone %d updated position to (%d,%d,%d).", droneI, pos.x, pos.y, pos.z);
        writeInLog(debugMsg);
        
        // Sinalizar que terminou de atualizar posição
        sem_post(&shm->sem_timestep_end);
    }
    
    snprintf(debugMsg, sizeof(debugMsg), "INFO: Drone %d finished all timesteps.", droneI);
    writeInLog(debugMsg);
      // Limpeza
    munmap(shm, shm_size);
    close(shm_fd);
}
/*
int checkCollision(int x, int y, int z, int droneId, int timestamp, int droneNumber, int gridSize) {
    // Se houver um drone naquele local, e se não for o mesmo drone, registra a colisão
    if (space[x][y][z] != -1 && space[x][y][z] != droneId) {
        int otherDroneId = space[x][y][z];
        char logMessage[256];
        snprintf(logMessage, sizeof(logMessage), "COLLISION: Drone %s collided with Drone %s at position (%d, %d, %d). Timestamp: %d.", 
                getDroneIdByIndex(droneId, droneNumber), getDroneIdByIndex(otherDroneId, droneNumber), x-(gridSize/2), y-(gridSize/2), z-(gridSize/2), timestamp);
        writeInLog(logMessage);
        // Imprime erro a vermelho no terminal
        fprintf(stderr, "\033[1;31m%s\033[0m\n", logMessage);

        // Set status of both drones to WARNING
        if (droneId >= 0 && droneId < droneNumber) {
            drones[droneId].status = WARNING;
        }
        if (otherDroneId >= 0 && otherDroneId < droneNumber) {
            drones[otherDroneId].status = WARNING;
        }

        return 1; // Retorna flag 1 - há colisão
    } else {
        return 0; // Sem colisão
    }
}*/

void handleCollisionSignal() {
    // Block all signals except SIGUSR1 while handling
    sigset_t block_mask, old_mask;
    sigfillset(&block_mask);
    sigdelset(&block_mask, SIGUSR1); // Allow SIGUSR1 itself

    sigprocmask(SIG_SETMASK, &block_mask, &old_mask);
    
    // Apenas processa o sinal - não precisa fazer nada aqui
    // A colisão já foi tratada no processo pai
    //printf("DEBUG: Collision signal received, processing...\n");
    
    sigprocmask(SIG_SETMASK, &old_mask, NULL);
}

void logFinalStatus(int droneNumber) {
    // Log status of all drones before freeing resources
    char statusMsg[128];
    writeInLog("\nINFO: Final status of drones:");
    for (int i = 0; i < droneNumber; i++) {
        const char *statusStr;
        if (drones[i].status == SAFE)
            statusStr = "SAFE";
        else if (drones[i].status == WARNING)
            statusStr = "WARNING";
        else
            statusStr = "UNVERIFIED";
        snprintf(statusMsg, sizeof(statusMsg), "- Drone %s is %s.", getDroneIdByIndex(i, droneNumber), statusStr);
        writeInLog(statusMsg);
    }
}

char* getDroneIdByIndex(int index, int droneNumber) {
    if (drones == NULL || index < 0 || index >= droneNumber) return NULL;
    return drones[index].id;
}