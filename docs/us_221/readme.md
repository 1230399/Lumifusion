# US221 - Add customer representative

## 1. Context

*CRM Collaborators can add new representatives for a customer.*

### 1.1 List of issues

**Github codes**: #16

## 2. Requirements

**US 221**
As a CRM Collaborator, I want to register a new representative of a customer.
The customer representative will also be a user of the system (Costumer App). There is no need to verify that customer representative’s email in the customer’s domain. Actually this could be extremely difficult or even impossible, and many users have emails outside the company’s domain.

### Acceptance Criteria:
- **US221.1:** Representative linked to a specific customer.
- **US221.2:** Email domain is not validated.
- **US221.3:** Each representative will be a distinct system user.

### Dependencies/References:

- The costumer profile.
- H2 database configured.

## 3. Analysis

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
- **Repository Pattern:** An abstraction layer between domain model and data storage that provides collection-like access to domain objects.

### 4.3. Acceptance Tests

**Test 1:** *Verifies that it is not possible to ...* -- Acceptance Criteria: US101.1

```
@Test(expected = IllegalArgumentException.class)
public void ensureXxxxYyyy() {
	...
}
````

## 5. Implementation

- **Artifacts used/created:** H2, Java, Costumer class, ...
- **Commit codes:** 7c89f54; 3552818

## 6. Integration/Demonstration

- I put the paper under water to see if it would get wet.
- Java testing.

## 7. Observations

*none*