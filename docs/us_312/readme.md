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
4. System prompts for drone type to model mapping
5. Collaborator provides mapping
6. System validates figure position (no consecutive duplicates)
7. System validates and stores the mapping
8. System updates proposal status to NOT_SIMULATED

### 4.2. Figure Validation Rules

When adding figures to a proposal:
- **Proposal Status Validation:** Proposal must be modifiable (not APPROVED, NOT_APPROVED, CUSTOMER_APPROVED, or SENT)
- **Customer Validation:** Customer must be valid and not in infringement status
- **Complete Mapping Validation:** All drone models in the proposal must be mapped in the association
- **Figure Position Validation:** No consecutive duplicate figures allowed
- **Drone Type Coverage:** Each figure must have valid drone type mappings to available drone models
- **Maximum Limits:** Maximum of 10 figures per proposal (domain constraint)
- **Sequential Indexing:** Figures are added with sequential index positions starting from 0

### 4.3. Enhanced Validation Mechanisms

The system implements several layers of validation:

1. **Pre-addition Checks:**
   - Verify proposal exists and is modifiable
   - Check customer status validity
   - Validate complete drone model association coverage

2. **Domain-level Validation:**
   - Consecutive duplicate figure prevention
   - Proper figure indexing
   - Mapping consistency between drone types and models

3. **Post-addition Actions:**
   - Mark proposal as NOT_SIMULATED to trigger re-simulation
   - Log action in audit history
   - Persist changes to repository

### 4.4. Error Handling

The system handles the following error conditions:
- **Invalid Proposal State:** Proposal in non-modifiable status
- **Customer Issues:** Deleted or irregular customer
- **Incomplete Associations:** Missing drone model mappings
- **Consecutive Duplicates:** Same figure in adjacent positions
- **Repository Errors:** Database persistence failures
- **Domain Constraint Violations:** Business rule violations

### 4.5. Applied Patterns
- **Aggregate Pattern:** ShowProposal aggregates figures and maintains consistency
- **Ubiquitous Language:** Ensures consistent terminology across the design and implementation
- **Entity:** Represents concepts with a distinct identity and lifecycle
- **Value Object:** Represents immutable, descriptive concepts without identity
- **Repository Pattern:** Abstraction layer between domain model and data storage
- **Factory Pattern:** DomainFactory creates figure associations with proper validation
- **Service Layer:** ShowProposalController orchestrates the operation

### 4.6. Updated Acceptance Tests

The following unit tests were implemented for the `AssociatedFigure` class to ensure correctness, robustness, and compliance with domain rules:

#### Constructor and Field Validation
- **Valid Construction:** Ensures an `AssociatedFigure` is created successfully with valid parameters.
- **Null Checks:** Throws `IllegalArgumentException` if `droneModel`, `type`, or `figure` is null.
- **Index Validation:** Throws `IllegalArgumentException` for negative index positions; accepts zero and positive values.
- **Type Field:** Accepts empty strings, various valid types, special characters, and long strings.

#### Getter Methods
- **Getters:** Validates that all getter methods return the correct values for each field.

#### Default Constructor
- **Default State:** Ensures the default constructor creates an object with null fields and index 0.

#### Edge Cases
- **Max Integer Index:** Handles `Integer.MAX_VALUE` as a valid index.
- **Sequential Indexes:** Confirms multiple `AssociatedFigure` instances with sequential indexes are created correctly.


### 4.6.1. GUI testing

**Test 1:** *Add a single active figure to a show proposal.*

**Given** a modifiable show proposal with valid customer and configured drone models,  
**When** the CRM Collaborator selects an active figure with complete drone type mappings,  
**Then** the figure is added to the proposal with proper indexing and mapping validation.

**Test 2:** *Add the same figure multiple times, but not consecutively.*

**Given** a show proposal with a figure at position 0,  
**When** the CRM Collaborator adds the same figure at position 2 (with different figure at position 1),  
**Then** the figure is added successfully with proper sequential indexing.

**Test 3:** *Prevent consecutive duplicate figures.*

**Given** a show proposal with figure X in the last position,  
**When** the CRM Collaborator tries to add the same figure X consecutively,  
**Then** the system rejects the addition through domain validation.

**Test 4:** *Validate complete drone model association.*

**Given** a show proposal with 3 drone models and a figure requiring drone type mappings,  
**When** the CRM Collaborator provides mapping for only 2 drone models,  
**Then** the system rejects the addition with "incomplete association" error.

**Test 5:** *Prevent modification of non-modifiable proposals.*

**Given** a show proposal in SENT status,  
**When** the CRM Collaborator attempts to add a figure,  
**Then** the system prevents modification and returns false.

**Test 6:** *Handle invalid customer scenarios.*

**Given** a show proposal associated with a deleted or irregular customer,  
**When** the CRM Collaborator attempts to add a figure,  
**Then** the system prevents modification due to customer status.

**Test 7:** *Trigger proposal re-simulation.*

**Given** a successfully added figure to a proposal,  
**When** the operation completes,  
**Then** the proposal status is marked as NOT_SIMULATED to ensure consistency.

## 5. Implementation

- **Artifacts used/created:**
  - **H2 Database:** For persistent storage of show proposals, figures, and associations
  - **Java:** Implementation language for domain logic, persistence, and application services
  - **Enhanced Entities and Value Objects:**
    - **ShowProposal:** Manages figure sequences with validation rules
    - **AssociatedFigure:** Represents figure-drone model associations with position indexing
    - **Figure:** Contains drone type requirements for mapping
    - **DroneModel:** Available models for association
    - **DroneModelQuantity:** Quantities of each model in the proposal
  - **Validation Services:**
    - **Customer Validation:** Checks customer status and validity
    - **Association Validation:** Ensures complete drone model coverage
    - **Status Validation:** Prevents modification of finalized proposals
  - **Enhanced Repositories:**
    - **ShowProposalRepository:** Persistence with status tracking
    - **FigureRepository:** Active figure retrieval
    - **DroneModelRepository:** Model availability checking
  - **Audit and Logging:**
    - **ActionHistoryService:** Tracks all figure addition operations
    - **NotificationService:** User feedback for validation failures

- **Key Implementation Enhancements:**
  1. **Multi-layer Validation:** Controller, domain, and repository level checks
  2. **Complete Association Verification:** `associationUsesAllDroneModels()` method
  3. **Status-based Modification Control:** `isShowUnmodifiableOrIrregularCustomer()` method
  4. **Automatic Status Updates:** Marking proposals as NOT_SIMULATED
  5. **Comprehensive Error Handling:** Try-catch with specific error messages
  6. **Audit Trail:** Complete action logging for compliance
  7. **Transaction Safety:** Atomic operations with rollback capability

## 6. Integration/Demonstration

- **Java Testing:**  
  Enhanced unit tests covering all validation scenarios including edge cases for consecutive duplicates, incomplete associations, and invalid customer states.

- **Repository Testing:**  
  Validation of persistence operations and constraint enforcement.

- **End-to-end Scenarios:**  
  Complete workflow testing from figure selection through validation to persistence.

## 7. Observations

none.