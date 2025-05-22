# US312 - Add figures to a proposal

## 1. Context

*A CRM Collaborator is able to add one of the available figures to a show proposal.*

### 1.1 List of issues

**Github codes**: #60

## 2. Requirements

**US312**
As a CRM Collaborator, I want to add one of the available figures to a show proposal.
Any active figure can be added to the show proposal. A figure may have more than one occurrence in a show, but never in two consecutive positions.
For each figure, it must be established the relation between each drone type in the figure and the drone models in the show.

### Acceptance Criteria:
- **US312.1:** List/select active figures;
- **US312.2:** Enforce no consecutive figure duplicates;
- **US312.3:** Allow multiple occurrences (but not followed);
- **US312.4:** Implement mapping from drone types in figure to actual model in proposal;
- **US312.5:** Validate and store mapping;

### Dependencies/References:

- The show proposal to associate.
- Enabled figures.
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

**Test 1:** *The representative should be deactivated successfully.*

``` java
    @Test
    void deactivateRepresentative() {
        CustomerController controller = new CustomerController();
        controller.createCostumer(
                TypeCostumer.REGULAR,
                StatusCostumer.CREATED,
                "PT123456789",
                "123 Main St",
                "City",
                "Portugal",
                "1234-999",
                "123456789",
                "John",
                "Doe"
        );
        long customerId = controller.findCustomerByVat("PT123456789");
        controller.addCostumerRepresentative(
                customerId,
                "Jane",
                "Smith",
                "Manager",
                "jane.smith@example.com",
                "987654321",
                "password123A!"
        );
        long repId = controller.listCustomerRepresentatives(customerId).get(0).internID;
        boolean result = controller.deativateRepresentative(customerId, repId);
        assertTrue(result, "Representative should be deactivated successfully");
    }
````

## 5. Implementation

- **Artifacts used/created:**
    - **H2 Database:** For persistent storage of customer and representative data.
    - **Java:** Implementation language for domain and persistence logic.
    - **Entities and Values:**
        - **Customer**
        - **Representative**
    - **Supporting Value Objects:** `Name`, `Position`, `Email`, `PhoneNumber`.


## 6. Integration/Demonstration

- **Java Testing:**  
  The functionality is verified through automated unit and integration tests, ensuring that representatives can be deactivated.

- **Practical Testing in the GUI:**  
  The feature is also tested in the application's graphical user interface, confirming that CRM collaborators can deactivate customer representatives through the provided screens and workflows.

## 7. Observations

*none*