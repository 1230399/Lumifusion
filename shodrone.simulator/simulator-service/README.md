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
- The file with all the figure/show positions and drones.
- The maximum number of collisions (threshold).

Example:
```
./simulator-service files/drone-movements.csv 3
```

This command will start the simulation with all the info in the files/drone-movements.csv, with a 3 collision threshold.

## Logging
The project includes a logging mechanism that records important events and errors in a report style. The logs are stored in `collision_log.log`. You can check this file for any issues or information regarding the simulation.

## CSV File Construction Guidelines

This CSV format is used to represent sequences of 3D coordinate positions associated with an ID. Each row corresponds to a single Drone ID (string) and a series of positional data in the format `(x,y,z)`.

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
### US261
blalalala
### US262
blalalala
### US263
blalalala
### US264
blalalala
### US265
blalalala

# Group Evaluation
With limited human resources, we were forced to optimize time and prioritize essential functionalities, which made it difficult to explore more complex or refined approaches.

| Name                       | Percentage |
|----------------------------|------------|
| 1230399 - Joana Gama       | %          |
| 1230744 - Ricardo Meireles | %          |
| 1230741 - Bruno Teixeira   | %          |
