# US235 - List show requests of client

## 1. Context

*CRM Managers and CRM Collaborators need visibility over all the show requests submitted by a specific customer, including their current status.*
*This feature enables support and strategic decision-making regarding customer follow-ups, proposal generation, or request prioritization.*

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
  - Request description
  - Schedule (date and time)
  - Number of drones
  - Duration
  - Geolocation
  - Current status (Pending, Approved, Rejected)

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

**Test 1:** *Verifies that it is not possible to ...* -- Acceptance Criteria: US101.1

```
@Test(expected = IllegalArgumentException.class)
public void ensureXxxxYyyy() {
	...
}
````

## 5. Implementation

- **Artifacts used/created:** H2, Java
- **Classes Created/Modified:** ShowRequest, Customer, ShowRequestDTO, ShowRequestListingController
- **Commit codes:** 0b9832
- 
## 6. Integration/Demonstration

- UI provides a dropdown or search field for selecting a customer.
- After selection, a table displays:
  - Description
  - Date and Time
  - Drone count
  - Duration
  - Location
  - Status
- Backend fetches the customer, retrieves the requests, maps to DTOs, and sends to the UI.
- Java testing.

## 7. Observations

Each Customer can have multiple ShowRequests, and each request has a status. This use case focuses only on read-only operations. 
This feature is especially useful for:
- Reviewing past activity from a client
- Identifying requests still waiting on proposals or simulations

Results can later support filtering by status or date range (enhancement idea).