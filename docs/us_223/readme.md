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

![Sequence Diagram](sequence-diagram-02.svg "Sequence Diagram")

### 4.2. Applied Patterns
- **Aggregate Pattern:** Organizes related entities to maintain consistency.
- **Ubiquitous Language:** Ensures consistent terminology across the design and implementation.
- **Entity:** Represents concepts with a distinct identity and lifecycle.
- **Value Object:** Represents immutable, descriptive concepts without identity.
- **Repository Pattern:** An abstraction layer between domain model and data storage that provides collection-like access to domain objects.

### 4.3. Acceptance Tests

**Test 1:** *Verify for valid inputs.*

``` java
    @Test
    void changePhoneNumber() {
        CustomerController controller = new CustomerController();
        controller.createCostumer(
                TypeCostumer.REGULAR,
                StatusCostumer.INFRINGEMENT,
                "PT123456789",
                "123 Main St",
                "City",
                "Portugal",
                "12345-0000",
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
        boolean result = controller.changePhoneNumber(customerId, repId, "111222333");
        assertTrue(result, "Phone number should be changed successfully");
        assertEquals("111222333", controller.listCustomerRepresentatives(customerId).get(0).phoneNumber.getNumber(), "Phone number should be changed successfully");
    }

    @Test
    void changeEmail() {
        CustomerController controller = new CustomerController();
        controller.createCostumer(
                TypeCostumer.REGULAR,
                StatusCostumer.CREATED,
                "PT123456789",
                "123 Main St",
                "City",
                "Portugal",
                "1234-000",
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
        boolean result = controller.changeEmail(customerId, repId, "new.email@example.com");
        assertTrue(result, "Email should be changed successfully");
        assertEquals("new.email@example.com", controller.listCustomerRepresentatives(customerId).get(0).email.getEmail(), "Email should be changed successfully");
    }
````

**Test 2:** *Verify all the inputed data on the value objects.*
``` java
    public class EmailTest
````
``` java
    public class PhoneNumberTest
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
  The functionality is verified through automated unit and integration tests, ensuring that representative's info stays up-to-date.

- **Practical Testing in the GUI:**  
  The feature is also tested in the application's graphical user interface, confirming that CRM collaborators can edit customer representative's info.

## 7. Observations

*none*