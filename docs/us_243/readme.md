# US243 - List Active Drones of a Given Model

## 1. Context

Drone Technicians need to list all active drones associated with a specific drone model. This supports drone assignment, simulation configuration, and inventory management.

### 1.1 List of Issues

**GitHub Codes**: #27

## 2. Requirements

**US243**  
As a Drone Tech, I want to list active drones of a given model in the inventory.

### Acceptance Criteria:

- **US243.1:** Drones can be listed per drone model.
- **US243.2:** Only drones with status ACTIVE are included.

### Dependencies/References:

- DroneModel entity
- Drone entity with status filter (ACTIVE)

## 3. Analysis

This listing is critical for show preparation and maintenance operations. It allows Drone Techs to filter drones per model and verify availability.

Each drone model aggregates its drones, and exposes only active ones using a dedicated method.

![Excerpt from the domain model](use-243.svg "List Active Drones")

## 4. Design

### 4.1. Realization

![Class Diagram](class-diagram-243.svg)

![Sequence Diagram](sequence-diagram-243.svg)

### 4.2. Applied Patterns

- **Aggregate Root:** DroneModel as entry point to associated drones.
- **Repository Pattern:** Used for fetching drone list.
- **DTO:** For transferring data between layers.

### 4.3. Acceptance Tests

No automated unit tests are provided because domain rules are encapsulated within the DroneModel aggregate.  
The method getActiveDrones() returns only drones with DroneStatus.ACTIVE. Filtering logic is isolated inside the entity.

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
  The use case fetches a DroneModel by ID, calls getActiveDrones(), and returns the result.

- Practical Testing in the GUI:  
  A Drone Tech selects a drone model, clicks "View Drones", and sees a list of all active drones, sorted or filtered as needed.

## 7. Observations

- Inactive drones (REMOVED, MAINTENANCE, BROKEN) are excluded.
- The method getActiveDrones() is already available and reusable across the system.
