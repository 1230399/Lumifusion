# US248 - Inactivate/Activate a figure category

## 1. Context

*Show Designers need to manage the lifecycle of figure categories.*
*A category can be activated (available for use) or inactivated (hidden or blocked for future use) without deleting it.*

### 1.1 List of issues

**Github codes**: #41

## 2. Requirements

**US 246**
As a Show Designer, I want to inactivate/activate an existing figure category in the figure category catalogue.
Inactivated categories cannot be used in new figures.

### Acceptance Criteria:
- **US248.1:** The user must be able to select an existing figure category.
- **US248.2:** The user can toggle the status (activate/inactivate) of the category.
- **US248.3:** The system persists the new status correctly.

### Dependencies/References:

- The costumer profile.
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
    public class CategoryTest
````
``` java
    public class DesignationTest
````

## 5. Implementation

- **Artifacts used/created:**
    - **H2 Database:** For persistent storage of customer and representative data.
    - **Java:** Implementation language for domain and persistence logic.
    - **Entities and Values:**
        - **Category**
        - **Designation**
        - **Status**


## 6. Integration/Demonstration

- **Java Testing:**  
  The functionality is verified through automated unit and integration tests, ensuring that all figure categories are updated.

- **Practical Testing in the GUI:**  
  The feature is also tested in the application's graphical user interface, confirming that Show Designers can update categories.

## 7. Observations

- *none*