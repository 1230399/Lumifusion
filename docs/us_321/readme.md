# US321 - Add maintenance type

## 1. Context

*Define a new type of maintenance applicable to all drones*

### 1.1 List of Issues

**GitHub Codes**: #68

## 2. Requirements

**US321**  
As a Drone Tech, I want to add a maintenance type. The maintenance types apply to all drone models.

### Acceptance Criteria:

- **US321.1:** A new maintenance type can be manually created by a Drone Tech.
- **US321.2:** Each maintenance type must have a unique abbreviation/designation.
- **US321.3:** Each maintenance type must include a detailed description.
- **US321.4:** The system must validate uniqueness of abbreviations before creation.
- **US321.5:** All maintenance operations must be logged for audit purposes.
- **US321.6:** Support for editing existing maintenance types with validation.

### Dependencies/References:

- Designation value object for abbreviations
- Description value object for detailed descriptions
- H2 database configured for persistence
- ActionHistoryService for audit logging

## 3. Analysis

Maintenance types represent standardized categories of maintenance activities that can be performed on any drone in the system. Each maintenance type is defined by a unique abbreviation and a comprehensive description of the maintenance procedures involved.

The system ensures data integrity by:
- Enforcing unique abbreviations across all maintenance types
- Validating required fields during creation and updates
- Maintaining audit trails of all maintenance type operations
- Supporting both creation and modification of maintenance types

## 4. Design

### 4.1. Realization

![Class Diagram](class-diagram-321.svg "Class Diagram")

![Sequence Diagram](sequence-diagram-321.svg "Sequence Diagram")

The implementation follows a layered architecture with clear separation of concerns:

#### 4.1.1. Domain Layer
- **MaintenanceType Entity:** Core domain entity with validation rules
- **Designation Value Object:** Ensures proper abbreviation format
- **Description Value Object:** Handles maintenance descriptions

#### 4.1.2. Application Layer
- **MaintenanceController:** Orchestrates maintenance type operations
- **DomainFactory:** Centralizes entity creation with validation
- **MaintenanceTypeMapper:** Transforms between domain and DTO objects

#### 4.1.3. Persistence Layer
- **MaintenanceRepository:** Handles data storage and retrieval
- **H2 Database:** Persistent storage with JPA annotations

### 4.2. Validation and Business Rules

The system implements comprehensive validation mechanisms:

1. **Abbreviation Uniqueness:** Prevents duplicate maintenance type abbreviations
2. **Required Field Validation:** Ensures both abbreviation and description are provided
3. **Null Value Protection:** Domain objects reject null values with descriptive error messages
4. **Update Validation:** Maintains uniqueness constraints during modifications
5. **Audit Trail:** All operations logged through ActionHistoryService

### 4.3. Applied Patterns

- **Entity Pattern:** MaintenanceType as persistent domain entity with identity
- **Value Object Pattern:** Designation and Description as immutable value objects
- **Repository Pattern:** Abstraction layer for data access operations
- **Factory Pattern:** DomainFactory encapsulates creation logic and validation
- **Data Transfer Object (DTO):** MaintenanceTypeDTO for application layer communication
- **Mapper Pattern:** Bidirectional transformation between domain and DTO objects
- **Service Layer:** ActionHistoryService for cross-cutting audit concerns

### 4.4. Acceptance Tests

The following unit tests were implemented for the `MaintenanceType` domain entity:

```java
package domain.maintenance;

import domain.valueObjects.Description;
import domain.valueObjects.Designation;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MaintenanceTypeTest {

  @Test
  void ensureDefaultConstructorCreatesEmptyMaintenanceType() {
    MaintenanceType maintenanceType = new MaintenanceType();
    assertNull(maintenanceType.getId());
    assertNull(maintenanceType.getAbbreviation());
    assertNull(maintenanceType.getDescription());
  }

  @Test
  void ensureValidParametersCreateMaintenanceTypeSuccessfully() {
    Designation abbreviation = new Designation("PREV");
    Description description = new Description("Preventive maintenance");
    MaintenanceType maintenanceType = new MaintenanceType(abbreviation, description);
    assertNull(maintenanceType.getId());
    assertEquals(abbreviation, maintenanceType.getAbbreviation());
    assertEquals(description, maintenanceType.getDescription());
  }

  @Test
  void ensureNullAbbreviationThrowsException() {
    Description description = new Description("Test description");
    IllegalArgumentException exception = assertThrows(
      IllegalArgumentException.class,
      () -> new MaintenanceType(null, description)
    );
    assertEquals("Abbreviation cannot be empty", exception.getMessage());
  }

  @Test
  void ensureNullDescriptionThrowsException() {
    Designation abbreviation = new Designation("TEST");
    IllegalArgumentException exception = assertThrows(
      IllegalArgumentException.class,
      () -> new MaintenanceType(abbreviation, null)
    );
    assertEquals("Description cannot be null", exception.getMessage());
  }

  @Test
  void ensureBothNullParametersThrowsAbbreviationException() {
    IllegalArgumentException exception = assertThrows(
      IllegalArgumentException.class,
      () -> new MaintenanceType(null, null)
    );
    assertEquals("Abbreviation cannot be empty", exception.getMessage());
  }

  @Test
  void ensureChangeAbbreviationUpdatesSuccessfully() {
    Designation originalAbbreviation = new Designation("ORIG");
    Description description = new Description("Test description");
    MaintenanceType maintenanceType = new MaintenanceType(originalAbbreviation, description);
    Designation newAbbreviation = new Designation("NEW");
    maintenanceType.changeAbbreviation(newAbbreviation);
    assertEquals(newAbbreviation, maintenanceType.getAbbreviation());
    assertEquals(description, maintenanceType.getDescription());
  }

  @Test
  void ensureChangeAbbreviationWithNullThrowsException() {
    Designation abbreviation = new Designation("TEST");
    Description description = new Description("Test description");
    MaintenanceType maintenanceType = new MaintenanceType(abbreviation, description);
    IllegalArgumentException exception = assertThrows(
      IllegalArgumentException.class,
      () -> maintenanceType.changeAbbreviation(null)
    );
    assertEquals("New Abbreviation cannot be null.", exception.getMessage());
    assertEquals(abbreviation, maintenanceType.getAbbreviation());
  }

  @Test
  void ensureChangeDescriptionUpdatesSuccessfully() {
    Designation abbreviation = new Designation("TEST");
    Description originalDescription = new Description("Original description");
    MaintenanceType maintenanceType = new MaintenanceType(abbreviation, originalDescription);
    Description newDescription = new Description("New description");
    maintenanceType.changeDescription(newDescription);
    assertEquals(abbreviation, maintenanceType.getAbbreviation());
    assertEquals(newDescription, maintenanceType.getDescription());
  }

  @Test
  void ensureChangeDescriptionWithNullThrowsException() {
    Designation abbreviation = new Designation("TEST");
    Description description = new Description("Test description");
    MaintenanceType maintenanceType = new MaintenanceType(abbreviation, description);
    IllegalArgumentException exception = assertThrows(
      IllegalArgumentException.class,
      () -> maintenanceType.changeDescription(null)
    );
    assertEquals("New Description cannot be null.", exception.getMessage());
    assertEquals(description, maintenanceType.getDescription());
  }

  @Test
  void ensureMaintenanceTypesWithSameValuesAreEqual() {
    Designation abbreviation = new Designation("PREV");
    Description description = new Description("Preventive maintenance");
    MaintenanceType type1 = new MaintenanceType(abbreviation, description);
    MaintenanceType type2 = new MaintenanceType(abbreviation, description);
    assertEquals(type1, type2);
    assertEquals(type2, type1);
    assertEquals(type1.hashCode(), type2.hashCode());
  }

  @Test
  void ensureMaintenanceTypesWithDifferentAbbreviationsAreNotEqual() {
    Designation abbreviation1 = new Designation("PREV");
    Designation abbreviation2 = new Designation("CORR");
    Description description = new Description("Test description");
    MaintenanceType type1 = new MaintenanceType(abbreviation1, description);
    MaintenanceType type2 = new MaintenanceType(abbreviation2, description);
    assertNotEquals(type1, type2);
    assertNotEquals(type2, type1);
    assertNotEquals(type1.hashCode(), type2.hashCode());
  }

  @Test
  void ensureMaintenanceTypesWithDifferentDescriptionsAreNotEqual() {
    Designation abbreviation = new Designation("TEST");
    Description description1 = new Description("Description 1");
    Description description2 = new Description("Description 2");
    MaintenanceType type1 = new MaintenanceType(abbreviation, description1);
    MaintenanceType type2 = new MaintenanceType(abbreviation, description2);
    assertNotEquals(type1, type2);
    assertNotEquals(type2, type1);
    assertNotEquals(type1.hashCode(), type2.hashCode());
  }

  @Test
  void ensureMaintenanceTypeEqualsItself() {
    Designation abbreviation = new Designation("TEST");
    Description description = new Description("Test description");
    MaintenanceType maintenanceType = new MaintenanceType(abbreviation, description);
    assertEquals(maintenanceType, maintenanceType);
  }

  @Test
  void ensureMaintenanceTypeDoesNotEqualNull() {
    Designation abbreviation = new Designation("TEST");
    Description description = new Description("Test description");
    MaintenanceType maintenanceType = new MaintenanceType(abbreviation, description);
    assertNotEquals(null, maintenanceType);
  }

  @Test
  void ensureMaintenanceTypeDoesNotEqualDifferentClass() {
    Designation abbreviation = new Designation("TEST");
    Description description = new Description("Test description");
    MaintenanceType maintenanceType = new MaintenanceType(abbreviation, description);
    String notAMaintenanceType = "TEST";
    assertNotEquals(maintenanceType, notAMaintenanceType);
  }

  @Test
  void ensureDefaultConstructedMaintenanceTypesAreEqual() {
    MaintenanceType type1 = new MaintenanceType();
    MaintenanceType type2 = new MaintenanceType();
    assertEquals(type1, type2);
    assertEquals(type1.hashCode(), type2.hashCode());
  }

  @Test
  void ensureDefaultMaintenanceTypeDoesNotEqualMaintenanceTypeWithValues() {
    MaintenanceType defaultType = new MaintenanceType();
    MaintenanceType valueType = new MaintenanceType(
      new Designation("TEST"),
      new Description("Test description")
    );
    assertNotEquals(defaultType, valueType);
    assertNotEquals(valueType, defaultType);
  }

  @Test
  void ensureToStringReturnsCorrectFormat() {
    Designation abbreviation = new Designation("PREV");
    Description description = new Description("Preventive maintenance");
    MaintenanceType maintenanceType = new MaintenanceType(abbreviation, description);
    String expectedString = "MaintenanceType{name='" + abbreviation + "', description='" + description + "'}";
    assertEquals(expectedString, maintenanceType.toString());
  }

  @Test
  void ensureToStringHandlesNullValues() {
    MaintenanceType maintenanceType = new MaintenanceType();
    String expectedString = "MaintenanceType{name='null', description='null'}";
    assertEquals(expectedString, maintenanceType.toString());
  }

  @Test
  void ensureChangeAbbreviationMaintainsEquality() {
    Designation originalAbbreviation = new Designation("ORIG");
    Designation newAbbreviation = new Designation("NEW");
    Description description = new Description("Test description");
    MaintenanceType type1 = new MaintenanceType(originalAbbreviation, description);
    MaintenanceType type2 = new MaintenanceType(originalAbbreviation, description);
    assertEquals(type1, type2);
    type1.changeAbbreviation(newAbbreviation);
    assertNotEquals(type1, type2);
    type2.changeAbbreviation(newAbbreviation);
    assertEquals(type1, type2);
  }

  @Test
  void ensureChangeDescriptionMaintainsEquality() {
    Designation abbreviation = new Designation("TEST");
    Description originalDescription = new Description("Original");
    Description newDescription = new Description("New");
    MaintenanceType type1 = new MaintenanceType(abbreviation, originalDescription);
    MaintenanceType type2 = new MaintenanceType(abbreviation, originalDescription);
    assertEquals(type1, type2);
    type1.changeDescription(newDescription);
    assertNotEquals(type1, type2);
    type2.changeDescription(newDescription);
    assertEquals(type1, type2);
  }

  @Test
  void ensureMultipleChangesWorkCorrectly() {
    Designation originalAbbreviation = new Designation("ORIG");
    Description originalDescription = new Description("Original description");
    MaintenanceType maintenanceType = new MaintenanceType(originalAbbreviation, originalDescription);
    Designation newAbbreviation = new Designation("NEW");
    Description newDescription = new Description("New description");
    maintenanceType.changeAbbreviation(newAbbreviation);
    maintenanceType.changeDescription(newDescription);
    assertEquals(newAbbreviation, maintenanceType.getAbbreviation());
    assertEquals(newDescription, maintenanceType.getDescription());
  }

  @Test
  void ensureIdRemainsNullAfterChanges() {
    Designation abbreviation = new Designation("TEST");
    Description description = new Description("Test description");
    MaintenanceType maintenanceType = new MaintenanceType(abbreviation, description);
    assertNull(maintenanceType.getId());
    maintenanceType.changeAbbreviation(new Designation("NEW"));
    maintenanceType.changeDescription(new Description("New description"));
    assertNull(maintenanceType.getId());
  }
}
```

These tests cover creation, validation, mutation, equality, and string representation for the `MaintenanceType` entity, ensuring domain correctness and robustness.

## 5. Implementation

- **Artifacts used/created:**
  - **H2 Database:** Persistent storage of maintenance type data with JPA mapping
  - **Java:** Implementation language for domain logic and application services
  - **Entities and Value Objects:**
    - **MaintenanceType:** Core domain entity with unique identity
    - **Designation:** Value object for maintenance type abbreviations
    - **Description:** Value object for detailed maintenance descriptions
    - **MaintenanceTypeDTO:** Data transfer object for application layer
  
  - **Application Components:**
    - **MaintenanceController:** Primary application service for maintenance operations
    - **MaintenanceRepository:** Data access abstraction with CRUD operations
    - **MaintenanceTypeMapper:** Bidirectional mapping between domain and DTO
    - **DomainFactory:** Centralized entity creation with validation
    - **ActionHistoryService:** Audit logging for all maintenance operations
  
  - **Validation Infrastructure:**
    - **Uniqueness Validation:** Prevents duplicate abbreviations across system
    - **Required Field Validation:** Ensures data completeness
    - **Domain Invariants:** Entity-level validation in constructors and setters
    - **Error Handling:** Comprehensive error reporting through NotificationService

- **Key Implementation Features:**
  1. **Comprehensive Validation:** Multi-layer validation from value objects to application services
  2. **Audit Trail:** Complete operation logging for compliance and debugging
  3. **Data Integrity:** Unique constraints and null protection at domain level
  4. **Flexible Operations:** Support for both creation and modification of maintenance types
  5. **Error Handling:** Graceful failure handling with descriptive error messages
  6. **DTO Pattern:** Clean separation between domain and application layer representations

- **Maintenance Type Lifecycle:**
  1. **Validation:** Input validation at controller and domain levels
  2. **Uniqueness Check:** Verify abbreviation uniqueness across existing types
  3. **Entity Creation:** Domain factory creates validated MaintenanceType entity
  4. **Persistence:** Repository saves entity to H2 database
  5. **Audit Logging:** ActionHistoryService records operation details
  6. **Response:** Success/failure notification to calling layer

## 6. Integration/Demonstration

- **Domain Integration:**  
  MaintenanceType entities integrate seamlessly with drone maintenance workflows, providing standardized maintenance categorization across the system.

- **Application Service Integration:**  
  MaintenanceController provides clean API for GUI and other application components, handling validation and business logic transparently.

- **Database Integration:**  
  JPA annotations ensure proper persistence mapping with automatic ID generation and constraint enforcement.

- **Audit Integration:**  
  All maintenance type operations automatically logged through ActionHistoryService for compliance and monitoring.

- **Testing Strategy:**  
  Comprehensive unit tests cover domain validation, controller operations, and repository interactions.

## 7. Observations

Key architectural benefits include:
- **Domain-Driven Design:** Clear separation of domain logic from infrastructure concerns
- **Validation Strategy:** Multi-layer validation ensures data integrity at all levels
- **Audit Compliance:** Comprehensive logging supports operational monitoring and compliance
- **Extensibility:** Clean interfaces support future enhancements and integrations
- **Error Handling:** Graceful failure modes with descriptive feedback
