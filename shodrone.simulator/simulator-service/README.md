# LUMIFUSION - Simulator Service

## Overview
The LUMIFUSION - Simulator Service is a project designed to simulate the operation of multiple drones within a 3D space. It provides functionalities for managing the drones, logging events, and handling the allocation of the 3D space.

## Build Instructions
Use the provided `Makefile` to build the project by running (cleans the `.o` objects after creating the executable):
   ```
   make all c
   ```

## Usage
After building the project, you can run the simulator by executing the generated binary. The program requires three command-line arguments:
- The number of drones to simulate.
- The size of the 3D grid in which the drones will operate.
- TThe maximum number of collisions (threshold).

Example:
```
./simulator-service files/drone-movements.csv 3
```

This command will start the simulation with 5 drones in a 10x10x10 grid, with a 3 collision threshold.

## Logging
The project includes a logging mechanism that records important events and errors in a report style. The logs are stored in `collision_log.log`. You can check this file for any issues or information regarding the simulation.
