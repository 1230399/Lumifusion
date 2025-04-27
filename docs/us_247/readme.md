# US247 - List figure categories

## 1. Context

*Show Designers and CRM Collaborators need to view the list of available figure categories to make informed selections while creating or managing figures.*
*This feature enables users to view all figure categories, including their current status (active/inactive), ensuring transparency and better filtering in the figure catalogue.*

### 1.1 List of issues

**Github codes**: #40

## 2. Requirements

**US 247**
As a Show Designer or as a CRM Collaborator, I want to list all figure categories in the catalogue.
The category status information should be provided.

### Acceptance Criteria:
- **US247.1:** The system lists all figure categories.
- **US247.2:** The list must show category name and its current status (active/inactive).
- **US247.3:** Inactive categories may appear in the list but are not selectable in new figure creation flows.

### Dependencies/References:

- Domain: FigureCategory
- Value Objects: CategoryName, CategoryStatus
- H2 database configured.

## 3. Analysis

*Each FigureCategory:
- Is identified by a unique, case-insensitive name.
- Has a status to indicate if it’s currently available for use (Active / Inactive).
- Is associated with many Figure entities but can exist without them.*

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

**Test 1:** *Verifies that it is not possible to ...* -- Acceptance Criteria: US

```
@Test(expected = IllegalArgumentException.class)
public void ensureXxxxYyyy() {
	...
}

````

## 5. Implementation

- **Artifacts used/created:** H2, Java
- **Classes Created/Modified:** FigureCategory, CategoryName, CategoryStatus, FigureCategoryRepository, ListFigureCategoriesController, FigureCategoryDTO
- **Commit codes:** 0b9832

## 6. Integration/Demonstration

- UI shows a table or list view with name and status columns.
- Testing validated through controller unit tests

## 7. Observations

- Future enhancement could include filtering by status.

- Listing should be sorted alphabetically by default.

- Must ensure that category names are not duplicated in database (case-insensitive check).

