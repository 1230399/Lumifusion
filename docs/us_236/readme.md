# US236 - Edit show requests

## 1. Context

*A CRM Collaborator must be able to edit a show request of a client. However, only show requests that do not have an associated proposal can be edited.*
*This protects business logic by preventing changes after a proposal has been prepared based on the initial request.*

### 1.1 List of issues

**Github codes**: #38

## 2. Requirements

**US 236**
As CRM Collaborator, I want to edit a show requests of a client.
Only show requests without a proposal can be edited.

### Acceptance Criteria:
- **US236.1:** The CRM Collaborator selects a specific show request to edit.
- **US236.2:** The system must check if the show request is still without an associated proposal.
- **US236.3:** If it has no proposal: The user can edit description, schedule, duration, number of drones, and location.
- **US236.4:** If it already has a proposal: An error message must be shown.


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

**Test 1:** *Verifies that it is not possible to ...* -- Acceptance Criteria: US101.1

```
@Test(expected = IllegalArgumentException.class)
public void ensureXxxxYyyy() {
	...
}
````

## 5. Implementation

- **Artifacts used/created:** H2, Java, ShowRequest, ShowProposal, ShowRequestRepository, ShowProposalRepository, ShowRequestEditingController, ShowRequestEditDTO
- **Commit codes:** 0b9832

## 6. Integration/Demonstration

- Form in UI loads selected ShowRequest fields into editable form.
- System checks if associated ShowProposal exists before allowing edit.
- System updates fields and saves if no proposal is attached.
- Java testing.

## 7. Observations
- Once a ShowProposal is created, a ShowRequest must become immutable.
- Fields allowed to be edited: description, date/time (schedule), location (lat/lng), duration, number of drones.