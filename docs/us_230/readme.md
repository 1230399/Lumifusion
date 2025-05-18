# US230 - Show request

## 1. Context

*CRM Collaborators must be able to register show requests.*

### 1.1 List of issues

**Github codes**: #19

## 2. Requirements

**US 230**
As a CRM Collaborator, I want to register a show request

### Acceptance Criteria:
- **US230.1:** CRM Collaborator selects a valid customer (Status CREATED, can't be DELETED or INFRINGEMENT).
- **US230.2:** Request includes:
  - Unique identifier (automatically generated)
  - Description of the show (text)
  - Schedule (date + time)
  - Duration (in minutes)
  - Number of drones (estimate)
  - Geolocation (latitude and longitude)
  - (Optional) Selection of a new figure
  - Exclusivity of the new figure (if selected)
  - Duration of the exclusivity: Lifetime or date of the end of the exclusivity
  - Description of the new figure (if selected)
- **US230.3:** The request is persisted and marked with status NOT_SIMULATED.

### Dependencies/References:

- The costumer profile.
- FIgure catalog.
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
    public class ShowRequestTest
````
``` java
    public class ExclusivityEndDateTest
````
``` java
    public class GeolocationTest
````
``` java
    public class NUmberOfDronesTest
````
``` java
    public class ScheduleTest
````
``` java
    public class ShowRequestIdentifierTest
````
``` java
    public class DescriptionTest
````
``` java
    public class DurationTest
````

## 5. Implementation

- **Artifacts used/created:**
  - **H2 Database:** For persistent storage of show requests.
  - **Java:** Implementation language for domain and persistence logic.
  - **Entities and Values:**
    - **ShowRequest**
  - **Supporting Value Objects:** `Description`, `Duration`.

## 6. Integration/Demonstration

- **Java Testing:**  
  The functionality is verified through automated unit and integration tests.

- **Practical Testing in the GUI:**  
  The feature is also tested in the application's graphical user interface, confirming that CRM collaborators can register new show requests through the provided screens and workflows.


## 7. Observations

*none*