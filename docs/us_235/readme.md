# US235 - List show requests of client

## 1. Context

*CRM Managers and CRM Collaborators need visibility over all the show requests submitted by a specific customer, including their current status.*

### 1.1 List of issues

**Github codes**: #37

## 2. Requirements

**US 235**
As CRM Manager or CRM Collaborator, I want to list all show requests of a client.
The show request status information should be provided.

### Acceptance Criteria:
- **US235.1:** The user selects or provides a valid customer's identity
- **US235.2:** The system returns all registered show requests for that customer.
- **US235.3:** The result includes:
  - Unique identifier
  - Schedule (date and time)
  - Number of drones
  - Duration (in minutes)
  - Geolocation (latitude and longitude)
  - Current status
  - Figure Sequence

### Dependencies/References:

- The costumer profile.
- H2 database configured.
- US230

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