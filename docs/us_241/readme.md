# US241 - Add Drone to Inventory

## 1. Context

The system must allow Drone Technicians to register physical drones of a previously defined drone model into the
inventory. Each drone must be uniquely identifiable via a serial number and associated with a model. This feature
enables future simulation, deployment, and maintenance tracking.

### 1.1 List of Issues

**GitHub Codes**: #25

## 2. Requirements

**US241**  
As a Drone Tech, I want to add drones of an existing type to inventory. For each drone the serial number has to be
stored.  
This must also be achieved by a bootstrap process.

### Acceptance Criteria:

- **US241.1:** A new drone can be manually registered by a Drone Tech.
- **US241.2:** Each drone must be linked to a previously registered drone model.
- **US241.3:** Each drone must have a unique serial number.
- **US241.4:** The drone's status must be set to ACTIVE upon creation.
- **US241.5:** Acquisition date must be stored.

### Dependencies/References:

- DroneModel entity (must exist)
- SerialNumber embedded value object
- DroneStatus enumeration
- H2 database configuration

## 3. Analysis

Each physical drone is uniquely identified by a serial number and is associated with a specific DroneModel. Drones are
initially marked as ACTIVE and will be managed throughout their lifecycle (maintenance, removal, etc.).

This functionality is crucial to:

- Track drone availability and usage
- Simulate and assign drones in shows
- Enable maintenance and removal procedures
- Maintain inventory consistency

![Excerpt from the domain model](use-241.svg "Drone Inventory")

## 4. Design

### 4.1. Realization

![Class Diagram](class-diagram-241.svg)

![Sequence Diagram](sequence-diagram-241.svg)

### 4.2. Applied Patterns

- **Aggregate Pattern:** Drone is the root and owns its drones.
- **Entity:** Drone as a persistent unit with identity (serial number).
- **Value Object:** SerialNumber encapsulates and validates uniqueness.
- **Repository Pattern:** DroneRepository stores and retrieves drones.
- **Factory Pattern:** May be used for drone creation logic.

### 4.3. Acceptance Tests

There are no automated unit tests for this functionality since domain rules are entirely encapsulated in the Drone
entity.  
Validation and invariant enforcement are implemented in the constructor and domain methods, ensuring integrity at the
model level.  
This aligns with Domain-Driven Design (DDD) principles, where behavior and validity are enforced inside the aggregate.

## 5. Implementation

- **Artifacts used/created:**
    - **H2 Database:** For persistent storage of Drone data.
    - **Java:** Implementation language for domain and persistence logic.
    - **Entities and Values:**
        - **Drone**
        - **DroneModel***
        - **SerialNumber**
        - **DroneStatus**
        - **RemovalReason**
    - **Supporting Value Objects:** `RemovalDate`, `AcquisitionDate`, `MaintenanceDate`.
  

## 6. Integration/Demonstration

- Java/Domain Integration:  
  Drones are created via application services or controllers. They are validated and persisted with their associated
  model.

- Practical Testing in the GUI:  
  A Drone Tech accesses the Drone Inventory menu, selects an existing model, enters a serial number, and adds the drone
  to the system.

## 7. Observations

- Serial number must be unique; duplication should be prevented at creation.
- All drones start with ACTIVE status; other statuses (REMOVED, BROKEN, etc.) are managed through different use cases.
