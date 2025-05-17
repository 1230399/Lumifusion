# US242 - Remove Drone from Inventory

## 1. Context

Drone Technicians must be able to remove a drone from the active inventory. When a drone is removed, the system must store the reason and the date of removal. This ensures traceability and supports inventory audits and operational integrity.

### 1.1 List of Issues

**GitHub Codes**: #26

## 2. Requirements

**US242**  
As a Drone Tech, I want to remove a specific drone from the inventory. The reason for removal and the date must be stored.

### Acceptance Criteria:

- **US242.1:** Drone Tech can select a drone and mark it as REMOVED.
- **US242.2:** A reason for removal must be provided and stored.
- **US242.3:** The current timestamp must be recorded as the removal date.
- **US242.4:** The drone is no longer considered active after removal.

### Dependencies/References:

- Drone entity
- RemovalReason (value object)
- DroneStatus (REMOVED)

## 3. Analysis

Removing a drone from the inventory does not delete it from the database. Instead, it updates its status and logs the removal metadata. This ensures historical tracking of drone lifecycle and supports traceability.

Examples of removal reasons include: “Damaged beyond repair”, “Lost in field”, “Decommissioned”.

![Excerpt from the domain model](use-242.svg "Remove Drone")

## 4. Design

### 4.1. Realization

![Class Diagram](class-diagram-242.svg)

![Sequence Diagram](sequence-diagram-242.svg)

### 4.2. Applied Patterns

- **Aggregate Root:** Drone is the core aggregate updated.
- **Value Object:** RemovalReason encapsulates the removal message.
- **Entity:** Drone lifecycle managed internally.
- **Repository Pattern:** Used for fetching and updating drone state.

### 4.3. Acceptance Tests

There are no automated unit tests for this functionality since the business rules are enforced inside the Drone entity.  
Validation and behavior are embedded in the removeDrone(reason) method. This aligns with Domain-Driven Design (DDD) by centralizing domain logic in aggregates.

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
  The controller retrieves the drone, calls removeDrone(reason), and persists the change.

- Practical Testing in the GUI:  
  Drone Tech selects a drone from the inventory, clicks “Remove”, provides a reason, and confirms. UI shows updated status and logs removal data.

## 7. Observations

- Removal is a logical action, not a deletion.
- A drone marked as REMOVED is excluded from active drone lists (see US243).
