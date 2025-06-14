### Integrative project 4th semester ISEP-LEI

![Cover](docs/other/cover.svg)

# LUMIFUSION

## 1. Description of the Project

LUMIFUSION is a comprehensive software system developed for Shodrone, a company specializing in customized drone multimedia shows. The system consists of multiple integrated components that work together to provide a complete solution for drone show management, simulation, and execution.

### System Architecture

The LUMIFUSION system is composed of several interconnected applications:

- **Back-office Application**: Desktop application for comprehensive system management
- **Web Application**: Customer and representative interface for show requests and management
- **Testing App**: Socket server for external simulator communication and proposal validation
- **Drone Runner**: Socket server providing drone movement data and simulation support
- **Simulator**: External simulation system for drone show validation and safety verification

### Key Functionalities

- **Client Management**: Register and manage clients, their representatives, and request statuses
- **Show Requests**: Submit and track show requests through both desktop and web interfaces
- **Figure Library**: Maintain and expand a library of figures and sequences with custom DSL support
- **Proposal Management**: Create, simulate, and approve show proposals with detailed drone configurations
- **Simulation and Validation**: Run comprehensive simulations to detect collisions and ensure show feasibility
- **Real-time Communication**: Socket-based communication between simulation components
- **Scalability**: Distribute large-scale simulations across multiple servers for high-performance execution

The project leverages a Domain-Specific Language (DSL) for figure descriptions to maintain vendor neutrality and generate drone execution code via plugins. The system ensures synchronization and collision avoidance while supporting high-volume drone performances.

## 2. Planning and Technical Documentation

All project-related documentation, including technical specifications, design decisions, and planning artifacts, will be
maintained in the `docs` folder of the repository: [Planning and Technical Documentation](docs/readme.md).

## 3. How to Build

To build the project, a GitHub Actions is set up that automatically runs the process every day at 5:00 am. In addition,
there are various scripts available to make it easier to build the project locally:

- For Windows:

```bash
  ./build-all.bat
```

```bash
  ./quickbuild.bat
```

- For Linux/Unix:

```bash
  ./build-all.sh
```

```bash
  ./quickbuild.sh
```

Simply run the script corresponding to the operating system to generate the necessary artifacts.

## 4. How to Execute Tests

The tests are run automatically with each commit via GitHub Actions, which checks that Maven is configured correctly. To
run the tests locally, use the command:

```sh
  mvn test
```

## 5. How to Run

The LUMIFUSION system consists of multiple applications that can be run independently or together. Each component serves a specific purpose in the overall system architecture.

### Back-office Desktop Application

The main management interface can be executed using your preferred Java IDE by running the main class:

``` java
lumifusion.backoffice/src/main/java/hello/HelloWorld.java
```

This provides the comprehensive management interface for administrators, CRM managers, drone technicians, and show designers.

### Web Application (Customer Portal)

To run the web server application that provides the customer and representative interface:

``` java
lumifusion.webApp/src/main/java/hello2/HelloWorld.java
```

This will start the web server. By default, the application will be accessible at [http://localhost:8080](http://localhost:8080).

### Testing App (Simulation Server)

To run the testing application server that communicates with external simulators:

``` java
lumifusion.testingApp/src/main/java/Main.java
```

This server runs on **port 5000** and handles:
- `GET_ALL_WAITING_FOR_SIMULATION` - Returns proposals ready for simulation
- `SET_RESULT {id} {true/false}` - Sets simulation results for proposals

The testing app acts as a bridge between the main system and external simulation tools.

### Drone Runner (Data Server)

To run the drone runner server that provides drone movement data:

``` java
lumifusion.droneRunner/src/main/java/Main.java
```

This server runs on **port 3000** and supports the following commands:
- `GET_NUM_DRONES` - Returns the number of available drones
- `GET_MAX_COORDINATES` - Returns maximum coordinate boundaries
- `GET_MAX_TIMESTEPS` - Returns maximum simulation timesteps
- `GET_DRONE_ID_BY_INDEX {index}` - Returns drone ID for a given index
- `GET_POSITION_BY_INDEX_AND_TIMESTEP {index} {timestep}` - Returns drone position at specific time

The drone runner loads movement data from CSV files and provides real-time access to drone positioning information for simulations.

### Running the Complete System

For a full system deployment, you should run:

1. **Back-office Application** - For system administration and management
2. **Web Application** - For customer access (port 8080)
3. **Testing App** - For simulation communication (port 5000)
4. **Drone Runner** - For drone data services (port 3000)

Each component can be run independently using your preferred Java IDE, or alternatively through JARs provided as part of the continuous deployment process.

## 6. How to Install/Deploy into Another Machine (or Virtual Machine)

To install or deploy on another machine, follow the steps below:

1. Clone the project repository:
    ```sh
      git clone <URL_DO_REPOSITORIO>
    ```
2. Synchronize the project with Maven to download all the dependencies:
    ```sh
      mvn clean install
    ```
3. Use the build scripts to generate the artifacts needed to run the system.

### Port Configuration

Ensure the following ports are available on the target machine:
- **Port 8080**: Web Application (customer portal)
- **Port 5000**: Testing App (simulation server)
- **Port 3000**: Drone Runner (data server)

Depending on the target environment, additional adjustments may be necessary to ensure that the system is correctly configured and all components can communicate properly.

## 7. How to Generate PlantUML Diagrams

To generate plantuml diagrams for documentation execute the script:

- For Windows:

```bash
    ./generate-plantuml-diagrams.bat
```

- For Linux/Unix/MacOS:

```bash
    ./generate-plantuml-diagrams.sh
```





---
<p align="center" style="margin:0; padding:0;">
  <img src="docs/other/despicable-me-gru.gif" alt="Almost Done ehehe" style="display:block; width:100vw; max-width:100%; margin:0; padding:0;"/>
</p>
