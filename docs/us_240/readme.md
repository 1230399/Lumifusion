# US240 - Drone Model Creation

## 1. Context

The system must allow Drone Technicians to register new drone models, which include the model's behavior under different
wind conditions. This is fundamental to support future simulations and drone assignment processes.

### 1.1 List of Issues

**GitHub Codes**: #24

## 2. Requirements

**US240**  
As a Drone Tech, I want to create a drone model in the system.  
This must also be achieved by a bootstrap process. A drone model includes its behaviour under wind as a tolerance of the
drone’s position (x, y, z) as a function of the wind speed (x, y, z).

### Acceptance Criteria:

- **US240.1:** A new drone model can be manually created by a Drone Tech.
- **US240.2:** Wind tolerance behavior must be specified as a mapping of wind speeds to position deviation.
- **US240.3:** The creation must also be supported by a bootstrap mechanism.
- **US240.4:** A drone model must include:
    - name
    - description
    - wind tolerance
    - drone type
    - associated drone language

### Dependencies/References:

- WindTolerance embedded value object
- DroneLanguage entity
- DroneType entity

## 3. Analysis

Each drone model represents a type of drone hardware used in simulations and shows. The wind tolerance characteristic is
modeled through WindTolerance, which maps ranges of wind speed (in m/s) to positional deviations (in meters), and
indicates whether flying is safe.

Drone models are essential for:

- determining flight behavior under varying environmental conditions
- linking drones in inventory to their capabilities
- generating drone-specific code based on model and assigned language

![Excerpt from the domain model](use-240.svg "Drone Model Creation")

## 4. Design

### 4.1. Realization

![Class Diagram](class-diagram-240.svg)

![Sequence Diagram](sequence-diagram-240.svg)

### 4.2. Applied Patterns

- **Aggregate Pattern:** DroneModel as root for associated drones.
- **Entity: DroneModel:** as a perishable class with identity.
- **Value Object:** WindTolerance is an immutable-embedded object.
- **Repository Pattern:** Interface for storing and retrieving drone models.
- **Factory Pattern:** Encapsulates validation and creation logic for DroneModel.

### 4.3. Acceptance Tests

There are no automated unit tests for this functionality since the domain rule is entirely encapsulated in the
DroneModel entity.
Validation occurs in the constructor and domain methods of the class. This approach complies with Domain-Driven Design (
DDD) practices, where behavior is guaranteed by model invariants.

## 5. Implementation

**Artifacts used/created:**
    - **H2 Database:** For persistent storage of Drone Model data.
    - **Java:** Implementation language for domain and persistence logic.
    - **Entities and Values:**
        - **DroneModel**
        - **ModelName**
        - **DroneType**
        - **WindTolerance**
        - **DroneLanguage**
    - **Supporting Value Objects:**  `Description`.


## 6. Integration/Demonstration

- Java/Domain Integration:  
  DroneModel can be created via a use case/controller, which enforces creation with all required fields. WindTolerance
  is validated as part of the creation process.

- Practical Testing in the GUI:  
  A Drone Tech can use the interface to define a new model, specify tolerance rules, and confirm creation.

## 7. Observations

- DroneModel enforces invariants such as non-null name, description, drone type, and wind tolerance.
