# US245 - Add figure category

## 1. Context

*Show Designers must be able to add new categories to the figure category catalogue.*
*Each figure category helps organize different figures logically.*

### 1.1 List of issues

**Github codes**: #39

## 2. Requirements

**US 245**
As a Show Designer, I want to add a figure category to the figure category catalogue.
The category name must be unique (not case sensitive).

### Acceptance Criteria:
- **US245.1:** Show Designer can submit a new category name.
- **US245.2:** System must validate that no existing category (ignoring case) has the same name.
- **US245.3:** If validation passes, the category is saved successfully.
- **US245.3:** If the name already exists (case-insensitive match), the system shows an error.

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

- **Artifacts used/created:** H2, Java, FigureCategory, CategoryName, FigureCategoryRepository, FigureCategoryController
- **Commit codes:** 0b9832

## 6. Integration/Demonstration

- UI asks for new figure category name.
- Backend verifies if name exists case-insensitively. If not, saves and confirms. Otherwise, shows an error about duplicate name.
- Java testing.

## 7. Observations

*none*