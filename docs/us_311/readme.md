# US311 - Add drones to a proposal

## 1. Context

*CRM Collaborators must be able to configure the drone models for a show proposal.*

### 1.1 List of issues

**Github codes**: #81

## 2. Requirements

**US 230**
As a CRM Collaborator, I want to configure the list of drone models (number of drones and model) of a show proposal.

### Acceptance Criteria:
- **US311.1:** CRM Collaborator can select one or more drone models from the list of active drones in the inventory.
- **US311.2:** For each model, the number of drones in the proposal must not exceed the number of active drones of that model in the inventory.
- **US311.3:** There is no need to check if the drones are used in another show on the same date.

### Dependencies/References:

- Drone inventory.
- Show proposal.
- Drone model.
- H2 database configured.

## 3. Analysis

*This section should also include supporting diagrams/artifacts (such as domain model; use case diagrams, etc.),*

![Excerpt from the domain model](use-01.svg "Excerpt from the domain model")

## 4. Design

### 4.1. Realization

![Class Diagram](class-diagram-01.svg "Class Diagram")

![Sequence Diagram](sequence-diagram-01.svg "Sequence Diagram")

### 4.2. Applied Patterns
- **Aggregate Pattern:** Organizes related entities to maintain consistency.
- **Ubiquitous Language:** Ensures consistent terminology across the design and implementation.
- **Entity:** Represents concepts with a distinct identity and lifecycle.
- **Value Object:** Represents immutable, descriptive concepts without identity.
- **Service:** Coordinates tasks that don't naturally belong to any entity or value object.

### 4.3. Acceptance Tests

**Test 1:** *Verify all the inputed data.*

``` java
    public class xxxx
````

## 5. Implementation

- **Artifacts used/created:**
  - **H2 Database:** For persistent storage of show requests.
  - **Java:** Implementation language for domain and persistence logic.
  - **Entities and Values:**
    - ****
  - **Supporting Value Objects:** `xxx`, `yyy`.

## 6. Integration/Demonstration

- **Java Testing:**  
  The functionality is verified through automated unit and integration tests.

- **Practical Testing in the GUI:**  
  The feature is also tested in the application's graphical user interface, confirming that CRM collaborators can register new show requests through the provided screens and workflows.


## 7. Observations

*none*