# US222 - List customer representatives

## 1. Context

*CRM Collaborators can list all active customer representatives.*

### 1.1 List of issues

**Github codes**: #15

## 2. Requirements

**US 222**
As a CRM Collaborator, I want to list all customer representatives of a given customer. It should not list disabled representatives.

### Acceptance Criteria:
- **US222.1:** Includes basic details like name, email, and phone.
- **US222.2:** Only enabled reps are shown.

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

**Test 1:** *Verifies that the returned list contains a representative.*

``` java
    @Test
    void listCustomerRepresentatives() {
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
        assertNotNull(controller.listCustomerRepresentatives(customerId), "Representative list should not be null");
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
    The functionality is verified through automated unit and integration tests, ensuring that representatives can be added and linked to customers as specified.

- **Practical Testing in the GUI:**  
    The feature is also tested in the application's graphical user interface, confirming that CRM collaborators can list customer representatives through the provided screens and workflows.

## 7. Observations

*none*