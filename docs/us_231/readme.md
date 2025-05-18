# US231 - Approve or Reject Show Request

## 1. Context

*CRM Collaborators must be able to approve or reject show requests.*

*This includes verifying the customer's status, ensuring the show request details are valid, and updating the request status to either Approved or Rejected.*

### 1.1 List of issues

**Github codes**: #20

---

## 2. Requirements

**US231**
As a CRM Collaborator, I want to approve or reject a show request.

### Acceptance Criteria:

* **US231.1:** The request must have the status "Pending" to be approved or rejected.
* **US231.2:** The system validates the customer's status. The customer must not be "Deleted" or "Infringement".
* **US231.3:** The system updates the show request status:

  * "Approved": If all criteria are met.
  * "Rejected": If the criteria are not met (e.g., invalid customer or request).

### Dependencies/References:

* Valid show requests (created via US230).
* Customer profile and status.
* H2 database configured.

---

## 3. Analysis

### 3.1 Supporting Diagrams


#### Use Case Diagram

![use-231.svg](use-231.svg)
---

## 4. Design

### 4.1. Realization

#### Class Diagram

![class-diagram-231.svg](class-diagram-231.svg)
#### Sequence Diagram
![sequence-diagram-231.svg](sequence-diagram-231.svg)

---

### 4.2. Applied Patterns

* **Aggregate Pattern:** Ensures consistency between related entities and value objects.
* **Ubiquitous Language:** Maintains consistent terminology across the design and implementation.
* **Entity:** Represents domain concepts with distinct identities and lifecycles (e.g., ShowRequest, Customer).
* **Value Object:** Encapsulates descriptive concepts without identity (e.g., RequestStatus).
* **Service:** Coordinates domain logic that doesn't naturally belong to an entity or value object.

---

### 4.3. Acceptance Tests

Based on our actual test implementation, the following key tests validate the core functionality:

**Test 1:** Verifies that figures with exclusive type can be properly created.

```java
@Test
void shouldCreateFigureWithExclusiveType() {
    Figure figure = new Figure(validCatalogCode, validVersion, validStyle, exclusiveType, 
                              validDescription, validDuration, validDslCode, validDslVersion, categories);

    assertEquals(exclusiveType, figure.getType());
    assertEquals(Status.ACTIVATED, figure.getStatus());
    assertEquals(validCatalogCode, figure.getCatalogCode());
}
```

**Test 2:** Verifies that invalid figure types are properly rejected.

```java
@Test
void shouldThrowExceptionForInvalidFigureType() {
    FigureType invalidType = null;

    IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> {
        new Figure(validCatalogCode, validVersion, validStyle, invalidType, 
                  validDescription, validDuration, validDslCode, validDslVersion, categories);
    });

    assertEquals("Figure requires customer or type EXCLUSIVE", thrown.getMessage());
}
```

**Test 3:** Verifies that figures can be decommissioned, changing their status accordingly.

```java
@Test
void shouldDecommissionFigure() {
    Figure figure = new Figure(validCatalogCode, validVersion, validStyle, exclusiveType, 
                              validDescription, validDuration, validDslCode, validDslVersion, categories);
    assertEquals(Status.ACTIVATED, figure.getStatus());

    figure.decommissionFigure();
    assertEquals(Status.DEACTIVATED, figure.getStatus());
}
```