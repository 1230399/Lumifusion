# US236 - Edit show requests

## 1. Context

*A CRM Collaborator must be able to edit a show request of a client.*

### 1.1 List of issues

**Github codes**: #38

## 2. Requirements

**US 236**
As CRM Collaborator, I want to edit a show requests of a client.
Only show requests without a proposal can be edited.

### Acceptance Criteria:
- **US236.1:** The CRM Collaborator selects a specific show request to edit.
- **US236.2:** The system must check if the show request is still without an associated proposal.
- **US236.3:** The user can edit:
  - Description of the show (text)
  - Schedule (date + time)
  - Duration (in minutes)
  - Number of drones (estimate)
  - Geolocation (latitude and longitude)
  - Show request status
  - Selection of a new figure
  - Exclusivity of the new figure (if selected)
  - Duration of the exclusivity: Lifetime or date of the end of the exclusivity
  - Description of the new figure (if selected)
- **US236.4:** If it already has a proposal: An error message must be shown.


### Dependencies/References:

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