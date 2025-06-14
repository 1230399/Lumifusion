# US378 - Remote Drone Connection Testing

## 1. Context

*Connect remote drones (simulated or real) over the network to the Show Simulator.*

This user story focuses on establishing network communication between remote drone systems and the Show Simulator, enabling distributed drone operations across different network nodes.

### 1.1 List of issues

**Github codes**: #63

## 2. Requirements

**US378**  
As a Drone Tech, I want to connect a Remote Drone running at a remote network node to the Show Simulator.

### Acceptance Criteria:
- **US378.1:** Establish TCP socket connection between remote drone and simulator
- **US378.2:** Remote drone must receive position commands from simulator
- **US378.3:** Simulator must track remote drone positions in real-time
- **US378.4:** Handle network disconnections gracefully
- **US378.5:** Support multiple concurrent remote drone connections
- **US378.6:** Validate drone movement data through CSV-based testing

### Dependencies/References:

- Network connectivity between drone nodes and simulator
- TCP socket communication protocol
- CSV drone movement data for testing scenarios
- DroneRunner module for data processing
- Show Simulator collision detection system

## 3. Analysis

The system implements a network-based architecture where remote drones connect to the Show Simulator via TCP sockets. The DroneRunner module serves as a data provider, loading drone movement patterns from CSV files and responding to simulator requests over the network.

### 3.1 Network Communication Flow

1. **DroneRunner Server**: Loads CSV data and listens on port 3000
2. **Simulator Client**: Connects to DroneRunner to fetch drone data
3. **Data Exchange**: Real-time position updates via socket communication
4. **Collision Detection**: Simulator processes positions and detects conflicts

### 3.2 CSV Testing Strategy

The testing approach utilizes various CSV files with different complexity levels:
- **drone-movements.csv**: Basic movement patterns
- **dronemovements4.csv**: Extensive dataset with complex trajectories (large-scale testing)
- Multiple drone scenarios with collision detection validation

## 4. Design

### 4.1. Network Architecture

![Class Diagram](class-diagram-01.svg "Remote Drone Class Diagram")

![Sequence Diagram](sequence-diagram-01.svg "Remote Drone Sequence Diagram")

The implementation follows a client-server architecture with socket-based communication:

#### 4.1.1. DroneRunner Server Components
- **Main.java:** TCP server listening on port 3000
- **CSVParser:** Loads and parses drone movement data
- **DroneProcessor:** Processes data requests from simulator
- **Socket Handler:** Manages individual client connections

#### 4.1.2. Simulator Client Components
- **csv-file.c:** Socket client for communicating with DroneRunner
- **socket_request_for_drone_position():** TCP connection management
- **Data Retrieval Functions:** Position and metadata requests
- **Network Error Handling:** Connection failure recovery

#### 4.1.3. Communication Protocol
- **Command-Response Pattern:** Text-based commands over TCP
- **Data Formats:** Structured responses (positions as "(x,y,z)")
- **Connection Management:** Per-request socket connections
- **Error Handling:** Graceful degradation on network failures

### 4.2. CSV Testing Framework

#### 4.2.1. Test Data Organization
- **Small Datasets:** Basic functionality validation
- **dronemovements4.csv:** Large-scale performance testing
- **Complex Trajectories:** Multi-drone collision scenarios
- **Edge Cases:** Boundary conditions and error scenarios

#### 4.2.2. Visual Testing Methodology
The testing approach emphasizes visual validation through:
1. **Real-time Position Tracking:** Console output showing drone movements
2. **Collision Detection Alerts:** Visual indicators when collisions occur
3. **Performance Monitoring:** Network latency and throughput observation
4. **Error Visualization:** Network disconnection and recovery patterns

### 4.3. Network Protocol Design

#### 4.3.1. Supported Commands
- **GET_NUM_DRONES:** Returns total number of drones in dataset
- **GET_MAX_COORDINATES:** Returns maximum coordinate values
- **GET_MAX_TIMESTEPS:** Returns simulation duration
- **GET_DRONE_ID_BY_INDEX {index}:** Returns drone identifier
- **GET_POSITION_BY_INDEX_AND_TIMESTEP {index} {timestep}:** Returns position data

#### 4.3.2. Response Formats
- **Numeric Data:** Plain text integers
- **Position Data:** Format "(x,y,z)" for coordinates
- **Error Handling:** Empty responses or connection termination

### 4.4. Applied Patterns
- **Client-Server Architecture:** Clear separation between data provider and consumer
- **Command Pattern:** Structured request-response communication
- **Socket Programming:** TCP-based reliable network communication
- **CSV Data Processing:** File-based test data management
- **Error Handling:** Graceful degradation on network failures

### 4.5. Testing Approach - Visual Validation

Testing was performed through visual observation and manual verification:

#### 4.5.1 Standard Test Cases
- **Basic Connectivity:** Verify socket connection establishment
- **Data Retrieval:** Validate correct drone position fetching
- **Multi-drone Scenarios:** Test concurrent drone operations
- **Network Resilience:** Simulate connection failures and recovery

#### 4.5.2 Large-Scale Testing with dronemovements4.csv
- **High-Volume Data:** Testing with extensive drone movement dataset
- **Performance Validation:** Network throughput under heavy load
- **Memory Management:** Large CSV file processing efficiency
- **Collision Detection:** Complex multi-drone interaction scenarios

The **dronemovements4.csv** file serves as the primary stress-test dataset, containing extensive drone trajectories that challenge both network communication and collision detection systems.

## 5. Implementation

### 5.1 Key Components

- **Network Communication Layer:**
  - **socket_request_for_drone_position()**: Core TCP client function
  - **DroneRunner Server**: Java-based TCP server on port 3000
  - **Connection Management**: Per-request socket handling
  - **Error Recovery**: Network failure handling mechanisms

- **Data Processing Components:**
  - **CSVParser.java**: Parses drone movement CSV files
  - **DroneProcessor.java**: Processes simulator data requests
  - **Position Retrieval Functions**: C functions for drone position access
  - **Data Format Conversion**: Between Java server and C client

- **Testing Infrastructure:**
  - **CSV Test Files**: Various complexity levels for testing
  - **dronemovements4.csv**: Large-scale performance testing dataset
  - **Visual Testing Tools**: Console output and logging systems
  - **Network Monitoring**: Connection status and performance tracking

### 5.2 Implementation Highlights

#### 5.2.1 Socket Communication
```c
// Establishes TCP connection to DroneRunner server
int socket_request_for_drone_position(const char *request, char *response_buffer, size_t response_size)
```

#### 5.2.2 Data Retrieval Functions
```c
// Retrieves drone position for specific timestep
Position get_drone_position_by_index_and_timestep(int drone_index, int timestep)
```

#### 5.2.3 Server-Side Processing
```java
// Handles position requests from simulator
String position = DroneProcessor.getPositionByIndexAndTime(index, timestep);
```

### 5.3 CSV Testing Framework

The testing methodology focuses on **dronemovements4.csv** as the primary validation dataset:
- **Large-Scale Data**: Extensive drone trajectories for stress testing
- **Complex Patterns**: Multi-drone collision scenarios
- **Performance Validation**: Network and processing performance under load
- **Visual Monitoring**: Real-time observation of drone movements and collisions

## 6. Integration/Demonstration

### 6.1 Network Integration Testing
- **TCP Socket Communication**: Successful connection between DroneRunner and Simulator
- **Data Exchange Validation**: Accurate position data transmission
- **Multi-drone Coordination**: Concurrent remote drone management
- **Error Recovery**: Graceful handling of network disconnections

### 6.2 CSV-Based Validation
- **dronemovements4.csv Testing**: Large-scale dataset processing validation
- **Performance Benchmarking**: Network throughput and latency measurement
- **Collision Detection**: Multi-drone interaction testing
- **Visual Verification**: Real-time monitoring of drone operations

### 6.3 System Integration
- **End-to-end Communication**: Complete data flow from CSV files to simulator
- **Network Reliability**: Stable operation under various network conditions
- **Scalability Testing**: Multiple concurrent drone connections
- **Data Integrity**: Accurate position data transmission and processing

## 7. Observations

### 7.1 Key Benefits
- **Network Scalability**: Support for distributed drone operations
- **CSV-Based Testing**: Flexible test data management through files
- **Visual Validation**: Effective manual testing through observation
- **Performance Testing**: Large-scale validation with dronemovements4.csv

### 7.2 Testing Methodology Advantages
- **Comprehensive Coverage**: dronemovements4.csv provides extensive test scenarios
- **Visual Feedback**: Real-time observation enables immediate issue detection
- **Flexible Data Sets**: Easy modification of test scenarios through CSV files
- **Performance Insights**: Large dataset reveals system limitations and capabilities

### 7.3 Network Architecture Benefits
- **Modularity**: Clear separation between data provider and simulator
- **Reliability**: TCP-based communication ensures data integrity
- **Extensibility**: Easy addition of new drone types and movement patterns
- **Maintainability**: Simple protocol allows easy debugging and modification
