# LUMIFUSION - Simulator Service

## Overview

The LUMIFUSION - Simulator Service is a project designed to simulate the operation of multiple drones within a 3D space.
It provides functionalities for managing the drones, logging events, and handling the allocation of the 3D space.

## Build Instructions

Use the provided `Makefile` to build the project by running (cleans the `.o` objects after creating the executable):

   ```
   make all c
   ```

## Usage

After building the project, you can run the simulator by executing the generated binary. The program requires three
command-line arguments:

- The file with all the figure/show positions and drones.
- The maximum number of collisions (threshold).

Example:

```
./simulator-service files/drone-movements.csv 3
```

This command will start the simulation with all the info in the files/drone-movements.csv, with a 3 collision threshold.

## Logging

The project includes a logging mechanism that records important events and errors in a report style. The logs are stored
in `collision_log.log`. You can check this file for any issues or information regarding the simulation.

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

## Solution diagram

![Diagram](README-files/diagram.svg)

## Realization of User Stories

### US261 - Initiate simulation

For this specification, we chose to develop a modular program (divided into multiple files), ensuring a clear separation
of responsibilities. Implemented in C and leveraging processes (forks), pipes, and signals, we successfully initialized
the simulation and established communication between the parent and child processes using inter-process mechanisms. Each
drone (spawned via fork) executes its own movement routine, defined in a CSV file. We utilized a 3D matrix—referred to
as SPACE—to index and track the positions of drones at each timestep.

### US262 - Capture drone movements

Using a unidirectional pipe from child to parent (with reading blocked on the child side and writing blocked on the
parent side), each drone process sends its position updates to the parent process. The parent process is then
responsible for detecting potential collisions and indexing the drone's position in the matrix.

### US263 - Detect collisions

In the parent process, upon receiving a position update, it immediately checks for collisions by verifying whether
another drone already occupies the same position in the SPACE matrix. If a collision is detected, the parent promptly
sends a SIGUSR1 signal to the offending drone and displays an error message on screen, as well as logging it in the
report. The collision counter is incremented, and before proceeding to the next timestep, the parent verifies whether
the number of collisions exceeds a predefined threshold. If it does, the program terminates with an error, indicating
that the simulation has failed. To properly end the simulation—whether normally or due to an error—auxiliary methods are
used to free allocated memory and terminate all drone processes via SIGTERM.

### US264 - Synchronization

This process relies on two synchronization mechanisms. Initially, when a drone process is ready to proceed to the next
timestep, it resets a synchronization flag and waits for a SIGUSR2 signal from the parent process. Upon receiving this
signal (the flag is setted to 1), the drone sends back an acknowledgment (ACK), allowing the parent process to count the
responses. The parent will only advance to the next timestep once all drones have sent their ACKs.

### US265 - Report

The simulation report is written sequentially and includes essential information such as the date and time of execution,
technical details (number of drones, grid size, and memory allocations), and the final outcome of the simulation.
Collision events are logged with their corresponding timestamps and positions. The simulation result—whether successful
or failed—is also clearly stated at the end of the report.

## Group Evaluation

With limited human resources, we were forced to optimize time and prioritize essential functionalities, which made it
difficult to explore more complex or refined approaches.

| Name                       | Percentage |
|----------------------------|------------|
| 1230399 - Joana Gama       | 20%        |
| 1230744 - Ricardo Meireles | 47.5%      |
| 1230741 - Bruno Teixeira   | 32.5%      |
