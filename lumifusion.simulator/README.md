# LUMIFUSION - Simulator Service

## Overview

The LUMIFUSION - Simulator Service implements a sophisticated hybrid simulation architecture that combines multi-threaded parent processes with independent child drone processes. The system uses shared memory for efficient inter-process communication, advanced synchronization mechanisms for real-time coordination, and socket-based communication for remote drone data retrieval.

## Architecture Overview

The simulator implements a hybrid approach combining:

- **Multi-threaded Parent Process**: Manages collision detection and report generation in dedicated threads
- **Child Drone Processes**: Independent processes for each drone using shared memory communication
- **Shared Memory IPC**: Efficient inter-process communication for position updates and collision data
- **Socket Communication**: TCP client connecting to DroneRunner server for remote drone data
- **Advanced Synchronization**: Semaphores, mutexes, and condition variables for robust coordination

## Build Instructions

Use the provided `Makefile` to build the project by running (cleans the `.o` objects after creating the executable):

```bash
make all c
```

## Usage

After building the project, you can run the simulator by executing the generated binary. The program requires one command-line argument:

- The maximum number of collisions (threshold)

Example:

```bash
./simulator-service 3
```

This command will start the simulation with data fetched from the DroneRunner server via sockets (ports 3000 and 5000), with a collision threshold of 3.

## Network Communication

### Socket Architecture

The simulator acts as a TCP client connecting to the DroneRunner server to fetch drone movement data:

- **Server Connection**: Connects to `10.0.2.2:3000` (DroneRunner server)
- **Protocol**: Text-based command-response over TCP
- **Data Exchange**: Real-time position requests and responses
- **Error Handling**: Graceful degradation on network failures

### Supported Socket Commands

The simulator sends these commands to retrieve drone data:

- `GET_NUM_DRONES`: Returns total number of drones in dataset
- `GET_MAX_COORDINATES`: Returns maximum coordinate values
- `GET_MAX_TIMESTEPS`: Returns simulation duration
- `GET_DRONE_ID_BY_INDEX {index}`: Returns drone identifier
- `GET_POSITION_BY_INDEX_AND_TIMESTEP {index} {timestep}`: Returns position data

### Response Formats

- **Numeric Data**: Plain text integers
- **Position Data**: Format "(x,y,z)" for coordinates
- **Error Handling**: Connection failures trigger retry mechanisms

## User Stories Implementation

### System Architecture
![Diagram](README-files/diagram.svg)

### US361 - Initialize Hybrid Simulation Environment with Shared Memory

**Objective**: Start simulation with multi-threaded parent process and multiple child drone processes communicating through shared memory.

**Implementation**:
- **Shared Memory Allocation**: Uses POSIX shared memory (`shm_open`, `mmap`) to create inter-process communication area
- **Dynamic Memory Layout**: Contains base structure with simulation metadata, dynamic drone arrays, and collision event storage
- **Thread Creation**: Parent process spawns dedicated threads using `pthread_create()` for collision detection and report generation
- **Process Spawning**: Each drone launched as independent process via `fork()`
- **Synchronization Setup**: Semaphores initialized with `PTHREAD_PROCESS_SHARED` for cross-process coordination

**Key Components**:
```c
// Shared memory structure
typedef struct {
    pthread_mutex_t mutex;
    pthread_cond_t cond_collision;
    pthread_cond_t cond_report;
    sem_t sem_timestep_start;
    sem_t sem_timestep_end;
    int drone_count;
    int collision_count;
    int current_timestep;
    // ... additional fields
} shm_data_t;
```

### US362 - Implement Function-Specific Threads in Parent Process

**Objective**: Create dedicated threads for collision detection and report generation operating concurrently and independently.

**Implementation**:
- **Collision Detection Thread**: `collision_detection_thread()` continuously monitors shared memory for position conflicts
- **Report Generation Thread**: `report_generation_thread()` compiles simulation results and responds to collision events
- **Thread Management**: Uses mutexes and condition variables for internal synchronization
- **Concurrent Operation**: Threads operate independently while maintaining data consistency

**Thread Functions**:
```c
void* collision_detection_thread(void* arg);
void* report_generation_thread(void* arg);
```

### US363 - Notify Report Thread via Condition Variables Upon Collision

**Objective**: Collision detection thread notifies report generation thread through condition variables for real-time reporting.

**Implementation**:
- **Real-time Monitoring**: Collision detection thread scans shared memory for overlapping drone positions
- **Immediate Notification**: Upon collision detection, signals report thread using `pthread_cond_signal(&shm->cond_collision)`
- **Thread-Safe Communication**: Proper mutex locking ensures safe data transfer between threads
- **Instant Response**: Report generation thread waits on condition variable for immediate collision processing

**Synchronization Flow**:
```c
// Collision detection signals report thread
pthread_mutex_lock(&shm_ptr->mutex);
// ... collision detected ...
pthread_cond_signal(&shm_ptr->cond_collision);
pthread_mutex_unlock(&shm_ptr->mutex);

// Report thread waits for collision notifications
pthread_cond_wait(&shm_ptr->cond_collision, &shm_ptr->mutex);
```

### US364 - Enforce Step-by-Step Simulation Synchronization

**Objective**: Synchronize simulation step-by-step progression using semaphores for lockstep advancement.

**Implementation**:
- **Timestep Coordination**: Main simulation loop uses semaphores to ensure all processes advance together
- **Semaphore Control**: 
  - `sem_timestep_start`: Signals beginning of each timestep to all drones
  - `sem_timestep_end`: Signals completion of position updates from drones
- **Lockstep Progression**: Parent waits for all drones before advancing to next timestep
- **Socket Integration**: Position data fetched via socket during each timestep

**Synchronization Sequence**:
1. Parent signals timestep start: `sem_post(&shm->sem_timestep_start)`
2. Drones update positions from socket data in shared memory
3. Drones signal completion: `sem_post(&shm->sem_timestep_end)`
4. Parent waits for all: `sem_wait(&shm->sem_timestep_end)`
5. Collision detection processes current timestep
6. Advance to next timestep

### US365 - Generate and Store Final Simulation Report

**Objective**: Generate comprehensive report detailing simulation outcomes, collision events, and validation results.

**Implementation**:
- **Real-time Logging**: Report generation thread maintains continuous log of simulation events
- **Comprehensive Data**: Includes global simulation info, collision events with timestamps, drone statuses, and final results
- **File Output**: Complete report saved to `collision_log.log`
- **Immediate Updates**: Collision events logged in real-time as they occur

**Report Contents**:
- Simulation metadata (drone count, grid size, threshold, timestamp)
- Real-time collision events with precise timestamps and positions
- Individual drone execution statuses (SAFE, WARNING, UNVERIFIED)
- Overall simulation result (PASSED/FAILED)
- Network communication statistics

## Technical Implementation

### Shared Memory Management

**Dynamic Allocation**:
```c
size_t shm_size = calculate_shm_size(drone_count, max_collisions);
shm_fd = shm_open(shm_name, O_CREAT | O_RDWR, 0666);
ftruncate(shm_fd, shm_size);
shm_ptr = mmap(NULL, shm_size, PROT_READ | PROT_WRITE, MAP_SHARED, shm_fd, 0);
```

**Memory Layout**:
- Base structure: `shm_data_t`
- Drone array: `shm_drone_t[drone_count]`
- Collision array: `shm_collision_t[max_collisions]`

### Socket Communication Layer

**Connection Management**:
```c
int socket_request_for_drone_position(const char *request, char *response_buffer, size_t response_size) {
    int sock = socket(AF_INET, SOCK_STREAM, 0);
    // ... connection setup ...
    connect(sock, (struct sockaddr *)&server_addr, sizeof(server_addr));
    send(sock, request, strlen(request), 0);
    recv(sock, response_buffer, response_size - 1, 0);
    close(sock);
    return 0;
}
```

**Data Retrieval Functions**:
```c
int get_num_drones_from_csv();
int get_max_coordinate_from_csv();
int get_max_timesteps_from_csv();
char* get_drone_id_by_index_from_csv(int index);
Position get_drone_position_by_index_and_timestep(int drone_index, int timestep);
```

### Process and Thread Coordination

**Child Process Execution**:
```c
void executeMovementScript(int droneI, int timesteps, const char *shm_name) {
    // Connect to shared memory
    // Wait for timestep signals
    // Fetch position data via socket
    // Update shared memory
    // Signal completion
}
```

**Thread Management**:
```c
pthread_create(&collision_thread, NULL, collision_detection_thread, shm_ptr);
pthread_create(&report_thread, NULL, report_generation_thread, shm_ptr);
// ... simulation execution ...
pthread_join(collision_thread, NULL);
pthread_join(report_thread, NULL);
```

## Network Integration

### DroneRunner Communication

The simulator establishes TCP connections to the DroneRunner server to fetch real-time drone position data:

1. **Initialization Phase**: Retrieves simulation parameters (drone count, grid size, timesteps)
2. **Execution Phase**: Fetches individual drone positions for each timestep
3. **Error Handling**: Implements connection retry mechanisms and graceful degradation

### Data Flow

```
DroneRunner Server (Java) ←→ Simulator Client (C)
         ↓
   Shared Memory ←→ Drone Processes
         ↓
   Collision Detection Thread
         ↓
   Report Generation Thread
         ↓
   collision_log.log
```

## Performance Considerations

- **Memory Efficiency**: Dynamic shared memory allocation based on drone count
- **Thread Safety**: All shared memory access protected by mutexes
- **Network Optimization**: Per-request socket connections for reliability
- **Resource Management**: Proper cleanup of memory, threads, and processes

## Logging and Monitoring

The simulator provides comprehensive logging through:

- **Real-time Console Output**: Simulation progress and status updates
- **Detailed Log File**: Complete simulation history in `collision_log.log`
- **Error Reporting**: Network failures and system errors
- **Performance Metrics**: Network latency and throughput monitoring

## Error Handling

- **Network Failures**: Automatic retry mechanisms for socket connections
- **Memory Allocation**: Graceful handling of insufficient memory conditions
- **Process Management**: Clean termination of all child processes
- **Thread Synchronization**: Deadlock prevention and timeout mechanisms

## Group Evaluation

The hybrid architecture successfully balances performance and complexity, providing efficient inter-process
communication while maintaining clear separation of concerns through dedicated threads for specific functionalities.

| Name                       | Percentage |
|----------------------------|------------|
| 1230399 - Joana Gama       | 22.50%     |
| 1230744 - Ricardo Meireles | 47.50%     |
| 1230741 - Bruno Teixeira   | 30%        |
