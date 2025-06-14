# LUMIFUSION - Simulator Service

## Overview

The LUMIFUSION - Simulator Service is a project designed to simulate the operation of multiple drones within a 3D space
using a hybrid architecture that combines multi-threaded parent processes with child drone processes communicating via
shared memory. The system provides advanced synchronization mechanisms, real-time collision detection, and comprehensive
reporting capabilities.

## Architecture Overview

The simulator implements a hybrid approach combining:

- **Multi-threaded Parent Process**: Manages collision detection and report generation in dedicated threads
- **Child Drone Processes**: Independent processes for each drone using shared memory communication
- **Shared Memory IPC**: Efficient inter-process communication for position updates and collision data
- **Advanced Synchronization**: Semaphores, mutexes, and condition variables for robust coordination

## Build Instructions

Use the provided `Makefile` to build the project by running (cleans the `.o` objects after creating the executable):

   ```
   make all c
   ```

## Usage

After building the project, you can run the simulator by executing the generated binary. The program requires two
command-line arguments:

- The CSV file with all drone positions and movements
- The maximum number of collisions (threshold)

Example:

```
./simulator-service files/drone-movements.csv 3
```

This command will start the simulation with all the info in the files/drone-movements.csv, with a 3 collision threshold.

## Logging

The project includes a comprehensive logging mechanism that records important events and errors in a report style. The
logs are stored in `collision_log.log`. You can check this file for detailed information about simulation execution,
collision events, and final results.

## CSV File Construction Guidelines

This CSV format is used to represent sequences of 3D coordinate positions associated with an ID. Each row corresponds to
a single Drone ID (string) and a series of positional data in the format `(x,y,z)`.

```csv
ID;POSITIONS
00t0;(10,20,5);(11,21,6);(12,22,7);(13,23,8);(14,24,9)
abc7;(10,20,5);(16,26,11);(17,27,12);(18,28,13);(19,29,14)
d627;(12,18,7);(13,19,8);(14,20,9);(15,21,10);(16,22,11)
3332;(10,20,5);(21,31,13);(22,32,14);(23,33,15);(24,99,16)
```

## Solution Architecture

![Diagram](README-files/diagram.svg)

## Sprint 3: Implementation Details

### Hybrid Simulation Architecture

The system implements a sophisticated hybrid architecture that combines the benefits of multi-threading and
multi-processing:

#### Shared Memory Communication

- **Shared Memory Segment**: Allocated using POSIX shared memory (`shm_open`, `mmap`) to store drone positions,
  collision data, and synchronization primitives
- **Dynamic Memory Layout**: The shared memory contains:
    - Base structure (`shm_data_t`) with simulation metadata
    - Dynamic array of drone positions (`shm_drone_t`)
    - Dynamic array of collision events (`shm_collision_t`)
- **Inter-Process Data Sharing**: All drone processes and parent threads access the same memory region for real-time
  data exchange

#### Multi-Threaded Parent Process

The parent process spawns dedicated threads for specific functionalities:

1. **Main Simulation Thread**: Coordinates overall simulation flow and timestep progression
2. **Collision Detection Thread**: Continuously monitors shared memory for position conflicts
3. **Report Generation Thread**: Compiles simulation results and processes collision events

#### Advanced Synchronization Mechanisms

- **Semaphores**: Used for step-by-step simulation synchronization between parent and drone processes
    - `sem_timestep_start`: Signals the beginning of each timestep to all drones
    - `sem_timestep_end`: Signals completion of position updates from drones
- **Mutexes**: Protect shared memory access across processes (`pthread_mutex_t` with `PTHREAD_PROCESS_SHARED`)
- **Condition Variables**: Enable thread-to-thread communication within the parent process
    - `cond_collision`: Signals collision detection to report generation thread
    - `cond_report`: Coordinates report generation activities

### Realization of Sprint 3 User Stories

#### US361 - Initialize hybrid simulation environment with shared memory

- **Implementation**: The `create_shared_memory()` function allocates a POSIX shared memory segment containing all
  simulation data structures
- **Multi-threading**: Parent process creates dedicated threads using `pthread_create()` for collision detection and
  report generation
- **Child Processes**: Each drone is spawned as an independent process via `fork()`, connecting to the shared memory
  region
- **Synchronization Setup**: Semaphores are initialized with `PTHREAD_PROCESS_SHARED` attribute for cross-process
  synchronization

#### US362 - Implement function-specific threads in the parent process

- **Collision Detection Thread**: `collision_detection_thread()` continuously monitors drone positions in shared memory,
  detecting overlapping coordinates
- **Report Generation Thread**: `report_generation_thread()` waits for collision notifications and immediately logs
  collision events
- **Thread Management**: Mutexes (`pthread_mutex_t`) and condition variables (`pthread_cond_t`) ensure thread-safe
  operations
- **Concurrent Operation**: Threads operate independently while maintaining data consistency through proper
  synchronization

#### US363 - Notify report thread via condition variables upon collision

- **Real-time Notification**: When the collision detection thread identifies a position conflict, it immediately signals
  the report generation thread using `pthread_cond_signal(&shm->cond_collision)`
- **Condition Variable Waiting**: The report generation thread waits on the condition variable using
  `pthread_cond_wait()`, ensuring immediate response to collision events
- **Thread-Safe Logging**: Proper mutex locking ensures that collision data is safely transferred between threads and
  immediately logged to the report

#### US364 - Enforce step-by-step simulation synchronization

- **Timestep Coordination**: The main simulation loop uses semaphores to ensure all drone processes advance in lockstep
- **Synchronization Flow**:
    1. Parent signals timestep start to all drones (`sem_post(&shm->sem_timestep_start)`)
    2. Each drone updates its position in shared memory
    3. Drones signal completion (`sem_post(&shm->sem_timestep_end)`)
    4. Parent waits for all drones before proceeding (`sem_wait(&shm->sem_timestep_end)`)
- **Collision Processing**: After all drones update positions, collision detection occurs before advancing to the next
  timestep

#### US365 - Generate and store final simulation report

- **Comprehensive Reporting**: The report generation thread maintains a complete log of simulation events, including:
    - Global simulation information (drone count, grid size, threshold, timestamp)
    - Real-time collision events with precise timestamps and positions
    - Final drone statuses (SAFE, WARNING, UNVERIFIED)
    - Overall simulation result (PASSED/FAILED)
- **File Output**: All simulation data is written to `collision_log.log` for post-simulation analysis
- **Real-time Updates**: Collision events are logged immediately as they occur, ensuring accurate chronological records

### Technical Implementation Details

#### Memory Management

- **Dynamic Allocation**: Shared memory size is calculated based on drone count:
  `base_size + (drone_count * sizeof(shm_drone_t)) + (max_collisions * sizeof(shm_collision_t))`
- **Proper Cleanup**: Memory is properly deallocated using `munmap()`, `close()`, and `shm_unlink()` to prevent memory
  leaks

#### Process Communication

- **Position Updates**: Drone processes write position data directly to shared memory arrays
- **Signal Handling**: SIGUSR1 signals notify drones of collision events
- **Termination**: SIGTERM signals ensure clean process termination when threshold is exceeded

#### Thread Safety

- **Atomic Operations**: All shared memory access is protected by mutexes
- **Deadlock Prevention**: Consistent locking order and timeout mechanisms prevent deadlocks
- **Resource Management**: Threads are properly joined and resources are cleaned up on simulation completion

## Group Evaluation

The hybrid architecture successfully balances performance and complexity, providing efficient inter-process
communication while maintaining clear separation of concerns through dedicated threads for specific functionalities.

| Name                       | Percentage |
|----------------------------|------------|
| 1230399 - Joana Gama       | 20%        |
| 1230744 - Ricardo Meireles | 47.5%      |
| 1230741 - Bruno Teixeira   | 32.5%      |
