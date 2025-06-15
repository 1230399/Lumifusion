#include "ipc.h"
#include <stdio.h>
#include <string.h>
#include "../utils/utils.h"
#include "core.h"

void logFinalStatus(int droneNumber, shm_data_t *shm);
char* getDroneIdByIndex(int index, int droneNumber);

// Calculate total size needed for shared memory
size_t calculate_shm_size(int drone_count, int thr)
{
    // Tamanho base: estrutura principal da memória compartilhada
    size_t base_size = sizeof(shm_data_t);
    // Tamanho total para armazenar todos os drones
    size_t drones_size = drone_count * sizeof(shm_drone_t);
    // Número máximo de Colisões
    int max_collisions = thr;
    // Tamanho total para armazenar todas as colisões possíveis
    size_t collisions_size = max_collisions * sizeof(shm_collision_t);
    // Retorna o tamanho total necessário: base + drones + colisões
    return base_size + drones_size + collisions_size;
}

// Get pointer to drones array in shared memory
shm_drone_t *get_drones_array(shm_data_t *shm)
{
    return (shm_drone_t *)((char *)shm + sizeof(shm_data_t));
}

// Get pointer to collisions array in shared memory
shm_collision_t *get_collisions_array(shm_data_t *shm)
{
    // Calcula onde, dentro do bloco de memória compartilhada, começa o array de colisões, cabeçalho (shm_data_t), depois um array de drones, e oarray de colisões.
    char *base = (char *)shm + sizeof(shm_data_t);
    char *collisions_start = base + (shm->drone_count * sizeof(shm_drone_t));
    return (shm_collision_t *)collisions_start;
}

int create_shared_memory(const char *name, char* referencia, int drone_count, int trh,  int *fd, shm_data_t **ptr)
{
    size_t total_size = calculate_shm_size(drone_count, trh);

    *fd = shm_open(name, O_CREAT | O_RDWR, 0666);
    if (*fd < 0)
    {
        perror("shm_open");
        return -1;
    }
    if (ftruncate(*fd, total_size) == -1)
    {
        perror("ftruncate");
        close(*fd);
        return -1;
    }
    void *addr = mmap(NULL, total_size, PROT_READ | PROT_WRITE, MAP_SHARED, *fd, 0);
    if (addr == MAP_FAILED)
    {
        perror("mmap");
        close(*fd);
        return -1;
    }
    *ptr = (shm_data_t *)addr;

    // Limpar dados primeiro
    memset(*ptr, 0, total_size);

    // Initialize drone count and max collisions
    (*ptr)->drone_count = drone_count;
    (*ptr)->max_collisions = trh;
    (*ptr)->refrence = referencia;

    // Inicializar mutex e variáveis de condição para uso entre processos
    pthread_mutexattr_t mattr;
    // Declara um atributo para as variáveis de condição
    pthread_condattr_t cattr;
    // Inicializa o atributo do mutex
    pthread_mutexattr_init(&mattr);
    // Define o atributo do mutex para ser compartilhado entre processos
    pthread_mutexattr_setpshared(&mattr, PTHREAD_PROCESS_SHARED);
    // Inicializa o mutex compartilhado usando o atributo configurado
    pthread_mutex_init(&((*ptr)->mutex), &mattr);
    // Liberta recursos do atributo do mutex
    pthread_mutexattr_destroy(&mattr);
    // Inicializa o atributo da variável de condição
    pthread_condattr_init(&cattr);
    // Define o atributo da variável de condição para ser compartilhada entre processos
    pthread_condattr_setpshared(&cattr, PTHREAD_PROCESS_SHARED);
    // Inicializa a variável de condição para colisão usando o atributo configurado
    pthread_cond_init(&((*ptr)->cond_collision), &cattr);
    // Inicializa a variável de condição para relatório usando o atributo configurado
    pthread_cond_init(&((*ptr)->cond_report), &cattr);
    // Liberta recursos do atributo da variável de condição
    pthread_condattr_destroy(&cattr);

    // Inicializar semáforos para sincronização de timesteps
    if (sem_init(&((*ptr)->sem_timestep_start), 1, 0) != 0)
    {
        perror("sem_init timestep_start");
        return -1;
    }
    if (sem_init(&((*ptr)->sem_timestep_end), 1, 0) != 0)
    {
        perror("sem_init timestep_end");
        return -1;
    }

    // Inicializar campos básicos
    (*ptr)->current_timestep = 0;
    (*ptr)->simulation_started = 0; // Collision detection will start when this is set to 1
    return 0;
}

int destroy_shared_memory(const char *name, int fd, shm_data_t *ptr, size_t size)
{
    // Destruir semáforos
    sem_destroy(&(ptr->sem_timestep_start));
    sem_destroy(&(ptr->sem_timestep_end));

    // Destruir mutex e variáveis de condição
    pthread_mutex_destroy(&(ptr->mutex));
    pthread_cond_destroy(&(ptr->cond_collision));
    pthread_cond_destroy(&(ptr->cond_report));

    munmap(ptr, size);
    close(fd);
    shm_unlink(name);
    return 0;
}

// Thread para deteção de colisões
void *collision_detection_thread(void *arg)
{
    shm_data_t *shm = (shm_data_t *)arg;
    int last_timestep = -1;

    while (!shm->finished)
    {
        pthread_mutex_lock(&shm->mutex);

        // Wait for position updates or simulation to start
        while (!shm->finished && (!shm->simulation_started || shm->current_timestep == last_timestep)) {
            pthread_cond_wait(&shm->cond_report, &shm->mutex);
        }

        if (shm->finished) {
            pthread_mutex_unlock(&shm->mutex);
            break;
        }

        // Only check for collisions after simulation has started and when timestep changes
        if (shm->simulation_started && shm->current_timestep != last_timestep && shm->current_timestep >= 0)
        {
            last_timestep = shm->current_timestep;

            shm_drone_t *drones = get_drones_array(shm);
            shm_collision_t *collisions = get_collisions_array(shm);

            //printf("DEBUG: Collision detection for timestep %d\n", last_timestep);

            // Verifica colisões entre todos os drones
            for (int i = 0; i < shm->drone_count; i++)
            {
                for (int j = i + 1; j < shm->drone_count; j++)
                {
                    shm_drone_t *drone1 = &drones[i];
                    shm_drone_t *drone2 = &drones[j];

                    //printf("DEBUG: Checking collision between drone %d at (%d,%d,%d) and drone %d at (%d,%d,%d)\n",
                          // i, drone1->x, drone1->y, drone1->z,
                           //j, drone2->x, drone2->y, drone2->z);

                    // Verifica se os drones estão na mesma posição
                    if (drone1->x == drone2->x &&
                        drone1->y == drone2->y &&
                        drone1->z == drone2->z &&
                        drone1->timestamp == drone2->timestamp)
                    {
                        //printf("DEBUG: COLLISION FOUND between drones %d and %d at (%d,%d,%d)\n",
                          //     i, j, drone1->x, drone1->y, drone1->z);

                        // Registar colisão se ainda não foi registada para este timestep
                        int collision_exists = 0;
                        for (int k = 0; k < shm->collision_count; k++)
                        {
                            if (((collisions[k].drone1 == i && collisions[k].drone2 == j) ||
                                 (collisions[k].drone1 == j && collisions[k].drone2 == i)) &&
                                collisions[k].timestamp == drone1->timestamp)
                            {
                                collision_exists = 1;
                                break;
                            }
                        }

                        if (!collision_exists && shm->collision_count < shm->max_collisions)
                        {
                            collisions[shm->collision_count].drone1 = i;
                            collisions[shm->collision_count].drone2 = j;
                            collisions[shm->collision_count].x = drone1->x;
                            collisions[shm->collision_count].y = drone1->y;
                            collisions[shm->collision_count].z = drone1->z;
                            collisions[shm->collision_count].timestamp = drone1->timestamp;
                            
                            //printf("DEBUG: Collision registered: drones %d,%d at (%d,%d,%d) timestamp %ld\n",
                              //     i, j, drone1->x, drone1->y, drone1->z, drone1->timestamp);
                            
                            shm->collision_count++;
                        
                            // Notificar thread de relatório imediatamente após registar colisão
                            pthread_cond_signal(&shm->cond_collision);
                        }
                    }
                }
            }
        }

        pthread_mutex_unlock(&shm->mutex);

        // Small pause to avoid busy waiting
        usleep(1000);
    }

    return NULL;
}

// Thread para geração de relatórios
void *report_generation_thread(void *arg)
{
    shm_data_t *shm = (shm_data_t *)arg;

	writeGlobalInfo(shm->refrence, shm->drone_count, shm->grid_size, shm->max_collisions);

    while (!shm->finished)
    {
        pthread_mutex_lock(&shm->mutex);

        // Aguarda sinal de colisão ou finalização - CONDIÇÃO CORRIGIDA
        while (!shm->finished && shm->collision_count == shm->processed_collisions)
        {
            pthread_cond_wait(&shm->cond_collision, &shm->mutex);
        }

        shm_collision_t *collisions = get_collisions_array(shm);
        shm_drone_t *drones = get_drones_array(shm);
        

        // Verificar se deve terminar
        if (shm->finished)
        {
            // Se o status for UNVERIFIED (0), marcar como SAFE (2)
            if (!(shm->collision_count >= shm->max_collisions)) {
                for (int i = 0; i < shm->drone_count; i++) {
                    if (drones[i].status == 0) drones[i].status = 2;
                }
            }
            logFinalStatus(shm->drone_count, shm);
                
            char infoMsg[128];
            if (!(shm->collision_count >= shm->max_collisions)) {
                snprintf(infoMsg, sizeof(infoMsg), "\nINFO: Simulation passed without exceeding collision threshold, with %d collisions.", shm->collision_count);
                writeInLog(infoMsg);
            } else {
                snprintf(infoMsg, sizeof(infoMsg), "\nERROR: Simulation failed due to exceeding collision threshold, with %d collisions.", shm->collision_count);
                writeInLog(infoMsg);
            }

            pthread_mutex_unlock(&shm->mutex);
            break;
        }

        // Processar todas as colisões novas
        while (shm->processed_collisions < shm->collision_count)
        {
            shm_collision_t *collision = &collisions[shm->processed_collisions];

            // Log da colisão
            char collisionMsg[200];
            snprintf(collisionMsg, sizeof(collisionMsg),
                     "COLLISION DETECTED: Drone %s collided with Drone %s at (%d,%d,%d) at timestamp %ld",
                     getDroneIdByIndex(collision->drone1, shm->drone_count), 
                     getDroneIdByIndex(collision->drone2, shm->drone_count),
                     collision->x, collision->y, collision->z, collision->timestamp);
            writeInLog(collisionMsg);
            fprintf(stderr, "\033[1;31m%s\033[0m\n", collisionMsg);

            // Atualizar status dos drones envolvidos
            drones[collision->drone1].status = 1; // WARNING
            drones[collision->drone2].status = 1; // WARNING

            // Marcar esta colisão como processada
            shm->processed_collisions++;
        }

        pthread_mutex_unlock(&shm->mutex);
    }

    return NULL;
}

void logFinalStatus(int droneNumber, shm_data_t *shm) {
    shm_drone_t *drones_array = get_drones_array(shm);

    // Log status of all drones before freeing resources
    char statusMsg[128];
    writeInLog("\nINFO: Final status of drones:");
    for (int i = 0; i < droneNumber; i++) {
        const char *statusStr;
        if (drones_array[i].status == 2)
            statusStr = "SAFE";
        else if (drones_array[i].status == 1)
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
