# US223 - Edit customer representative

## 1. Context

*CRM Collaborators can update a representative’s contact info.*

### 1.1 List of issues

**Github codes**: #17

## 2. Requirements

**US 223**
As a CRM Collaborator, I want to edit the information (email and phone number) of a customer representative.

### Acceptance Criteria:
- **US223.1:** Editable fields: email, phone number. 
- **US223.2:** Changes saved immediately and shown in listings.

### Dependencies/References:

- The costumer profile with representatives associated.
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

- **Artifacts used/created:** H2, Java, getRepresentatives() method/function, ...
- **Commit codes:** 

## 6. Integration/Demonstration

- I put the paper under water to see if it would get wet.
- Java testing.

## 7. Observations

*none*