# US220 - Register Customer and Initial Representative

## 1. Context

CRM Collaborators are responsible for registering new customers into the system. Each customer must be created with an initial representative automatically associated. This process can also be executed during system bootstrap.

### 1.1 List of Issues

**GitHub Codes**: #14

## 2. Requirements

**US220**  
As a CRM Collaborator, I want to register a customer, and that the system automatically creates a customer representative for that customer.  
This must also be achieved by a bootstrap process. The customer representative will also be a user of the system (Customer App).

### Acceptance Criteria:

- **US220.1:** A customer and his representative can be created manually by a CRM Collaborator.
- **US220.4:** The customer and his representative registration process must also be available via bootstrap.
- **US220.3:** The representative becomes a distinct system user with access to the Customer App.
- **US220.4:** The customer’s initial status must be CREATED.

### Dependencies/References:

- Representative must be created with valid data.
- H2 database and bootstrap configuration.
- Integration with user authentication and role system (US210).

## 3. Analysis

Each new customer entity includes enterprise-level data (VAT, address, etc.) and must have at least one representative. The representative is registered as a system user but restricted to the Customer App functionalities.

![Excerpt from the domain model](use-220.svg "Customer and Representative")

## 4. Design

### 4.1. Realization

![Class Diagram](class-diagram-220.svg)

![Sequence Diagram](sequence-diagram-220.svg)

### 4.2. Applied Patterns
- **Aggregate Pattern:** Organizes related entities to maintain consistency.
- **Ubiquitous Language:** Ensures consistent terminology across the design and implementation.
- **Entity:** Represents concepts with a distinct identity and lifecycle.
- **Value Object:** Represents immutable, descriptive concepts without identity.
- **Repository Pattern:** An abstraction layer between domain model and data storage that provides collection-like access to domain objects.
- **Factory Pattern:** It serves to encapsulate the creation of complex objects or aggregates.

### 4.3. Acceptance Tests

- **Note**: There is no domain test to test this US.


## 5. Implementation

- **Artifacts used/created:**  
    - **H2 Database:** For persistent storage of customer and representative data.  
    - **Java:** Implementation language for domain and persistence logic.  
    - **Entities and Values:**  
        - **Customer**
        - **Representative**
    - **Supporting Value Objects:** `Customer Name`,`TypeCostumer`,`StatusCostumer`,`VatNumber`,`Address`,`PhoneNumber`,`Name`, `Password`, `Email`, `PhoneNumber`.

## 6. Integration/Demonstration

- **Java Testing:**  
    The functionality is verified through automated unit and integration tests, ensuring that costumers and his representative can be created.

- **Practical Testing in the GUI:**  
    The feature is also tested in the application's graphical user interface, confirming that CRM collaborators can register new customer and his representative through a specific menu.

## 7. Observations

*none*