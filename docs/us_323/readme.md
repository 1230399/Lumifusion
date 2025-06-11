# US323 - Edit maintenance type

## 1. Context

*Edit only those maintenance types with no existing records*

### 1.1 List of Issues

**GitHub Codes**: #71

## 2. Requirements

**US323**  
As a Drone Tech, I want to edit an existing maintenance type. Only maintenance types without stored maintenance records can be edited.

### Acceptance Criteria:

- **US323.1:** Only maintenance types without existing maintenance records can be edited.
- **US323.2:** Each maintenance type must maintain a unique abbreviation/designation after editing.
- **US323.3:** Both abbreviation and description can be modified during editing.
- **US323.4:** The system must validate uniqueness of abbreviations before updating.
- **US323.5:** All editing operations must be logged for audit purposes.
- **US323.6:** Prevent editing if maintenance records exist for the type.

### Dependencies/References:

- MaintenanceType entity from US321
- Designation value object for abbreviations
- Description value object for detailed descriptions
- MaintenanceRecord entity to check for existing records
- H2 database configured for persistence
- ActionHistoryService for audit logging

## 3. Analysis

This user story extends the maintenance type management functionality by allowing modifications to existing maintenance types, but with an important business constraint: only maintenance types that have never been used in actual maintenance operations can be edited.

The system ensures data integrity by:
- Checking for existing maintenance records before allowing edits
- Enforcing unique abbreviations across all maintenance types (excluding current record)
- Validating required fields during updates
- Maintaining audit trails of all modification operations
- Preserving referential integrity with maintenance records

Key business rules:
- **Immutability after use:** Once a maintenance type has been used in maintenance operations, it becomes immutable to preserve historical data integrity
- **Uniqueness validation:** Modified abbreviations must remain unique across the system
- **Complete validation:** Both abbreviation and description must pass validation rules
- **Audit compliance:** All modifications must be logged for regulatory compliance

![Excerpt from the domain model](use-323.svg "Maintenance Type Editing")

## 4. Design

### 4.1. Realization

![Class Diagram](class-diagram-323.svg "Class Diagram")

![Sequence Diagram](sequence-diagram-323.svg "Sequence Diagram")

The implementation builds upon US321's foundation with additional validation layers:

#### 4.1.1. Enhanced Domain Layer
- **MaintenanceType Entity:** Extended with change methods and validation
- **MaintenanceRecord Entity:** Referenced to check usage constraints
- **Designation Value Object:** Ensures proper abbreviation format
- **Description Value Object:** Handles maintenance descriptions

#### 4.1.2. Enhanced Application Layer
- **MaintenanceController:** Extended `editMaintenanceType` method with usage validation
- **MaintenanceRepository:** Additional methods to check for related records
- **MaintenanceRecordRepository:** Query methods for usage validation
- **Enhanced validation logic:** Multi-layer validation including usage checks

#### 4.1.3. Business Rule Enforcement
- **Usage Validation:** Check for existing maintenance records before allowing edits
- **Uniqueness Validation:** Ensure abbreviation uniqueness (excluding current record)
- **State Preservation:** Maintain referential integrity during updates
- **Audit Trail:** Complete logging of all modification attempts

### 4.2. Enhanced Validation Mechanisms

The system implements comprehensive validation for editing operations:

1. **Usage Constraint Validation:** Verify no maintenance records exist for the type
2. **Uniqueness Validation:** Ensure abbreviation uniqueness across other maintenance types
3. **Required Field Validation:** Both abbreviation and description must be valid
4. **Domain Invariant Protection:** Maintain entity consistency during updates
5. **Referential Integrity:** Preserve relationships with other domain entities
6. **Audit Trail:** Log all modification attempts (successful and failed)

### 4.3. Applied Patterns

- **Entity Pattern:** MaintenanceType with mutable behavior through controlled methods
- **Value Object Pattern:** Immutable Designation and Description objects
- **Repository Pattern:** Enhanced with usage validation queries
- **Specification Pattern:** Business rule validation for edit eligibility
- **Factory Pattern:** DomainFactory for creating updated value objects
- **Service Layer:** ActionHistoryService for audit logging
- **Data Transfer Object (DTO):** Clean layer separation for data transfer

## 5. Implementation

- **Artifacts used/created:**
  - **Enhanced MaintenanceController:** Extended with `editMaintenanceType` method
  - **MaintenanceRecord Entity:** For checking usage constraints
  - **Enhanced MaintenanceRepository:** Additional query methods for usage validation
  - **MaintenanceRecordRepository:** Repository for maintenance record queries
  - **Business Rule Services:** Usage validation and constraint enforcement
  
  - **Enhanced Application Components:**
    - **MaintenanceController.editMaintenanceType():** Core editing functionality with validation
    - **Usage Validation Service:** Checks for existing maintenance records
    - **Enhanced Uniqueness Validation:** Excludes current record from uniqueness checks
    - **Domain Update Methods:** `changeAbbreviation()` and `changeDescription()`
    - **Extended Audit Logging:** Tracks all modification attempts and outcomes
  
  - **Validation Infrastructure:**
    - **Multi-layered Validation:** Controller, domain, and repository level checks
    - **Usage Constraint Enforcement:** Business rule validation for edit eligibility
    - **Referential Integrity Checks:** Maintain data consistency across relationships
    - **Enhanced Error Reporting:** Specific error messages for different failure scenarios

- **Key Implementation Features:**
  1. **Usage-Based Edit Control:** Only unused maintenance types can be modified
  2. **Enhanced Uniqueness Validation:** Proper handling during edit operations
  3. **Atomic Updates:** All-or-nothing modification approach
  4. **Comprehensive Audit Trail:** Complete logging of edit attempts and outcomes
  5. **Error Handling:** Specific error messages for different constraint violations
  6. **Data Integrity:** Maintains consistency across all related entities

- **Enhanced Maintenance Type Edit Lifecycle:**
  1. **Edit Request Validation:** Verify maintenance type exists and is editable
  2. **Usage Constraint Check:** Ensure no maintenance records exist for the type
  3. **Uniqueness Validation:** Verify abbreviation uniqueness (excluding current record)
  4. **Domain Update:** Apply changes through controlled domain methods
  5. **Persistence:** Save updated entity to database
  6. **Audit Logging:** Record successful modification
  7. **Response:** Success confirmation to calling layer

## 6. Integration/Demonstration

- **Enhanced Domain Integration:**  
  EditMaintenanceType functionality integrates with existing maintenance workflows while preserving data integrity through usage constraints.

- **Repository Integration:**  
  Enhanced repositories provide usage validation queries and maintain referential integrity during updates.

- **Business Rule Enforcement:**  
  System enforces the critical business rule that maintenance types become immutable once used in actual maintenance operations.

- **Audit Integration:**  
  All edit attempts (successful and failed) are logged through ActionHistoryService for complete audit trails.

- **Error Handling Integration:**  
  Comprehensive error reporting helps users understand why certain maintenance types cannot be edited.

## 7. Observations

Key architectural benefits include:
- **Data Integrity:** Preserves historical maintenance data consistency
- **Business Rule Enforcement:** Clear implementation of usage-based editing constraints
- **Audit Compliance:** Complete tracking of all modification attempts
- **Error Transparency:** Clear feedback when editing is not permitted
- **Referential Integrity:** Maintains consistency across related entities
- **Future-Proofing:** Design supports additional editing constraints if needed