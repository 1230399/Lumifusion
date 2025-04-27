# US221 - Add customer representative

## 1. Context

*CRM Collaborators must be able to register show requests.*

*This includes selecting the customer, providing the show’s geolocation, duration, number of drones, and schedule (date + time).*

### 1.1 List of issues

**Github codes**: #19

## 2. Requirements

**US 230**
As a CRM Collaborator, I want to register a show request

### Acceptance Criteria:
- **US230.1:** CRM Collaborator selects a valid customer (must not be Deleted or in Infringement status).
- **US230.2:** Request includes:
  - Description (text)
  - Schedule (date + time)
  - Duration
  - Number of drones (estimate)
  - Geolocation (lat/lng)
- **US230.3:** The request is persisted and marked with status Pending.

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

**Test 1:** *Verifies that it is not possible to ...* -- Acceptance Criteria: US230.1

```
@Test(expected = IllegalArgumentException.class)
public void ensureXxxxYyyy() {
	...
}
````

## 5. Implementation

- **Artifacts used/created:** H2, Java
- **Classes Created/Modified:** ShowRequest, Schedule, Geolocation, RequestDescription, NumberOfDrones, Duration, RequestStatus, Customer, ShowRequestRepository, CustomerRepository, ShowRequestController, ShowRequestService, ShowRequestDTO
- **Commit codes:** 0b9832

## 6. Integration/Demonstration

- Form in UI collects: customer, time, date, description, location, drone count.
- Backend validates and persists.
- Java testing.

## 7. Observations

*Ensure geographic coordinates are within valid bounds*