# US312 - Add figures to a proposal

## 1. Context

*A CRM Collaborator is able to add one of the available figures to a show proposal.*

### 1.1 List of issues

**Github codes**: #60

## 2. Requirements

**US312**
As a CRM Collaborator, I want to add one of the available figures to a show proposal.
Any active figure can be added to the show proposal. A figure may have more than one occurrence in a show, but never in two consecutive positions.
For each figure, it must be established the relation between each drone type in the figure and the drone models in the show.

### Acceptance Criteria:
- **US312.1:** List/select active figures;
- **US312.2:** Enforce no consecutive figure duplicates;
- **US312.3:** Allow multiple occurrences (but not followed);
- **US312.4:** Implement mapping from drone types in figure to actual model in proposal;
- **US312.5:** Validate and store mapping;

### Dependencies/References:

- The show proposal to associate.
- Enabled figures.
- H2 database configured.

## 3. Analysis

![Excerpt from the domain model](use-01.svg "Excerpt from the domain model")

## 4. Design

### 4.1. Realization

![Class Diagram](class-diagram-01.svg "Class Diagram")

![Sequence Diagram](sequence-diagram-01.svg "Sequence Diagram")

The sequence for adding a figure to a proposal follows these steps:
1. CRM Collaborator requests to add a figure
2. System displays list of active figures
3. Collaborator selects a figure
4. System validates figure position (no consecutive duplicates)
5. System prompts for drone type to model mapping
6. Collaborator provides mapping
7. System validates and stores the mapping
8. System updates proposal status to NOT_SIMULATED

### 4.2. Figure Validation Rules

When adding figures to a proposal:
- Each figure must have valid drone type mappings
- No consecutive duplicate figures allowed
- Maximum of 10 figures per proposal
- Figure sequence must maintain proper ordering

### 4.3. Error Handling

The system handles the following error conditions:
- Invalid figure selection
- Duplicate consecutive positions
- Invalid drone type mapping
- Missing required mappings
- Exceeded maximum figure limit

### 4.4. Applied Patterns
- **Aggregate Pattern:** Organizes related entities to maintain consistency.
- **Ubiquitous Language:** Ensures consistent terminology across the design and implementation.
- **Entity:** Represents concepts with a distinct identity and lifecycle.
- **Value Object:** Represents immutable, descriptive concepts without identity.
- **Repository Pattern:** An abstraction layer between domain model and data storage that provides collection-like access to domain objects.

### 4.5. Acceptance Tests

**Test 1:** *Add a single active figure to a show proposal.*

**Given** a show proposal and a list of active figures,  
**When** the CRM Collaborator selects an active figure and adds it to the proposal,  
**Then** the figure is added to the proposal and the mapping between drone types and drone models is established.

**Test 2:** *Add the same figure multiple times, but not consecutively.*

**Given** a show proposal with a figure already added,  
**When** the CRM Collaborator adds the same figure again, but not in consecutive positions,  
**Then** the figure is added successfully.

**Test 3:** *Prevent consecutive duplicate figures.*

**Given** a show proposal with a figure in the last position,  
**When** the CRM Collaborator tries to add the same figure again consecutively,  
**Then** the system rejects the addition and displays an error.

**Test 4:** *Establish mapping between drone types and drone models.*

**Given** a figure with specific drone types and a show proposal with available drone models,  
**When** the CRM Collaborator adds the figure,  
**Then** the system prompts for and stores the mapping between each drone type in the figure and a drone model in the proposal.

**Test 5:** *Validate and store the mapping.*

**Given** a completed mapping between drone types and drone models,  
**When** the mapping is submitted,  
**Then** the system validates the mapping and stores it with the proposal.

## 5. Implementation

- **Artifacts used/created:**
  - **H2 Database:** For persistent storage of show proposals, figures, and mappings between drone types and models.
  - **Java:** Implementation language for domain logic, persistence, and application services.
  - **Entities and Value Objects:**
    - **ShowProposal:** Represents a proposal for a drone show, containing a sequence of figures and associated mappings.
    - **Figure:** Represents a figure that can be added to a show proposal.
    - **DroneType:** Value object representing a type of drone required by a figure.
    - **DroneModel:** Entity representing a specific drone model available for the show.
    - **FigureOccurrence:** Value object representing an instance of a figure within a show proposal.
    - **DroneTypeToModelMapping:** Value object representing the mapping between a drone type in a figure and a drone model in the proposal.
  - **Repositories:**
    - **ShowProposalRepository:** For storing and retrieving show proposals.
    - **FigureRepository:** For accessing available (active) figures.
    - **DroneModelRepository:** For accessing available drone models.
  - **Services:**
    - **ShowProposalService:** Application service for managing the addition of figures and enforcing business rules (e.g., no consecutive duplicates, mapping validation).
  - **Supporting Value Objects:** `FigureId`, `ShowProposalId`, `DroneTypeId`, `DroneModelId`.

- **Key Implementation Steps:**
  1. **List Active Figures:** Retrieve and display all active figures for selection.
  2. **Add Figure to Proposal:** Allow the CRM Collaborator to add a selected figure, enforcing that the same figure is not added in consecutive positions.
  3. **Allow Multiple Occurrences:** Permit the same figure to be added more than once, provided they are not consecutive.
  4. **Establish Mapping:** Prompt the user to map each drone type in the figure to a drone model available in the proposal.
  5. **Validate and Store Mapping:** Ensure the mapping is valid (e.g., all drone types are mapped to available models) and persist the mapping with the proposal.
  6. **Persistence:** Store updated show proposals, figures, and mappings in the H2 database.


## 6. Integration/Demonstration

- **Java Testing:**  
  Unit and integration tests for business rules (e.g., no consecutive duplicates, mapping validation).

- **Practical Testing in the GUI:**  
  GUI tests to verify user interactions for adding figures and establishing mappings.

## 7. Observations

*none*