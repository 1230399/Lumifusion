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
* **US231.2:** The system validates the customer’s status. The customer must not be "Deleted" or "Infringement".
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

#### Excerpt from the Domain Model

![class-diagram-231.svg](class-diagram-231.svg)
#### Use Case Diagram

![use-231.svg](use-231.svg)
---

## 4. Design

### 4.1. Realization

#### Class Diagram

![Class Diagram](class-diagram-us231.svg "Class Diagram")

#### Sequence Diagram
![sequence-diagram-231.svg](sequence-diagram-231.svg)

---

### 4.2. Applied Patterns

* **Aggregate Pattern:** Ensures consistency between related entities and value objects.
* **Ubiquitous Language:** Maintains consistent terminology across the design and implementation.
* **Entity:** Represents domain concepts with distinct identities and lifecycles (e.g., ShowRequest, Customer).
* **Value Object:** Encapsulates descriptive concepts without identity (e.g., RequestStatus).
* **Service:** Coordinates domain logic that doesn’t naturally belong to an entity or value object.

---

### 4.3. Acceptance Tests

**Test 1:** Verifies that only "Pending" requests can be approved or rejected.

```java
@Test(expected = IllegalArgumentException.class)
public void ensureOnlyPendingRequestsCanBeUpdated() {
    ShowRequest request = new ShowRequest();
    request.updateStatus(RequestStatus.APPROVED); // Throws exception if not pending
}
```

**Test 2:** Verifies that a request with a "Deleted" customer cannot be approved.

```java
@Test(expected = IllegalArgumentException.class)
public void ensureRequestWithDeletedCustomerCannotBeApproved() {
    Customer customer = new Customer(StatusCustomer.DELETED);
    ShowRequest request = customer.createShowRequest(...);
    request.updateStatus(RequestStatus.APPROVED); // Throws exception
}
```

---

## 5. Implementation

* **Artifacts used/created:** H2, Java
* **Classes Created/Modified:**

   * ShowRequest
   * RequestStatus
   * Customer
   * ShowRequestRepository
   * ShowRequestController
   * ShowRequestService
   * ShowRequestDTO
* **Commit codes:** abc123

---

## 6. Integration/Demonstration

* **Frontend:** The UI allows CRM Collaborators to select a show request and approve/reject it.
* **Backend:** The system validates the request and customer, then updates the status.
* **Testing:** Comprehensive unit tests ensure only valid requests are updated.

---

## 7. Observations

* Ensure proper error messages are displayed for invalid actions.
* Add audit logging for status updates to track changes made by CRM Collaborators.
