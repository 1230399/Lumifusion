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
- **Factory Pattern:** It serves to encapsulate the creation of complex objects or aggregates.

### 4.3. Acceptance Tests

**Test 1:** *Verifies that it is possible to create the Representative (linked to a customer)* -- Acceptance Criteria: US221.1

``` java
    @Test
    void addCostumerRepresentative() {
        CustomerController controller = new CustomerController();
        controller.createCostumer(
                TypeCostumer.REGULAR,
                StatusCostumer.CREATED,
                "ES123456789",
                "123 Main St",
                "City",
                "Ukraine",
                "1234-000",
                "123456789",
                "John",
                "Doe"
        );
        long customerId = controller.findCustomerByVat("ES123456789");
        boolean result = controller.addCostumerRepresentative(
                customerId,
                "Jane",
                "Smith",
                "Manager",
                "jane.smith@example.com",
                "987654321",
                "password12A!"
        );
        assertTrue(result, "Representative should be added successfully");
    }
````

**Test 2:** *Verify via GUI and H2 database that an error occurs if the system attempts to validate the representative's email domain (e.g., shodrone.com). Email domain validation should not be enforced.* — Acceptance Criteria: US221.2

**Test 3:** *Verify via GUI and H2 database that a new system user is created for each representative added.* — Acceptance Criteria: US221.3

**Test 4:** *Verify all the inputed data on the value objects.*
``` java
    public class EmailTest
````
``` java
    public class NameTest
````
``` java
    public class PhoneNumberTest
````
``` java
    public class PositionTest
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
    The feature is also tested in the application's graphical user interface, confirming that CRM collaborators can register new customer representatives through the provided screens and workflows.

## 7. Observations

*none*