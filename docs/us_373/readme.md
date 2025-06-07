# US373 - Get show information

## 1. Context

*The customer portal should have all the information relative to that customer's orders.*

### 1.1 List of issues

**Github codes**: #67

## 2. Requirements

**US373**  
As a Customer, I want to get the details of a show (scheduled or in the past), including the show ID, number of drones, duration, location, figures, drone models, and status.

### Acceptance Criteria:
- **US373.1:** Fetch show by ID or selection.
- **US373.2:** Returned info must include:
  - Show ID
  - Number of drones
  - Duration
  - Location (latitude, longitude)
  - Figures (list, with code and description)
  - Drone models (list, with model name and type)
  - Status (e.g., scheduled, completed, cancelled)
- **US373.3:** Display read-only info to customer.

### Dependencies/References:

- There must exist an order for the client.
- The client must exist in the system.
- H2 database configured.

## 3. Analysis

The system must provide a way for customers to view all relevant details of their shows. This includes not only the basic show information (ID, number of drones, duration, location), but also the list of figures and drone models used, and the current status of the show.

![Excerpt from the domain model](use-01.svg "Excerpt from the domain model")

## 4. Design

### 4.1. Realization

- The backend exposes an endpoint or service to fetch show details by ID.
- The returned data structure contains all required fields (see Acceptance Criteria).
- The frontend displays this information in a read-only format.

![Class Diagram](class-diagram-01.svg "Class Diagram")

![Sequence Diagram](sequence-diagram-01.svg "Sequence Diagram")

### 4.2. Applied Patterns
- **Aggregate Pattern:** Organizes related entities to maintain consistency.
- **Entity:** Represents concepts with a distinct identity and lifecycle.
- **Value Object:** Represents immutable, descriptive concepts without identity.
- **Repository Pattern:** An abstraction layer between domain model and data storage that provides collection-like access to domain objects.

### 4.3. Acceptance Tests

**Test 1:** *Customer can fetch show details by selecting a show from their order history.*

```java
@Test
void customerFetchesShowDetailsById() {
  ShowController controller = new ShowController();
  Show show = controller.getShowById("SHOW123");
  assertNotNull(show, "Show details should be returned for a valid show ID");
}
```

**Test 2:** *Show details include all required information (ID, number of drones, duration, location, figures, drone models, status).*

```java
@Test
void showDetailsIncludeAllRequiredInformation() {
  ShowController controller = new ShowController();
  Show show = controller.getShowById("SHOW123");
  assertEquals("SHOW123", show.getId());
  assertTrue(show.getNumberOfDrones() > 0, "Number of drones should be specified");
  assertTrue(show.getDuration() > 0, "Duration should be specified");
  assertNotNull(show.getLocation(), "Location should be included");
  assertNotNull(show.getFigures(), "Figures should be included");
  assertNotNull(show.getDroneModels(), "Drone models should be included");
  assertNotNull(show.getStatus(), "Status should be included");
}
```

**Test 3:** *Customer can only view (read-only) show information.*

```java
@Test
void customerCanOnlyViewShowInformation() {
  ShowController controller = new ShowController();
  Show show = controller.getShowById("SHOW123");
  assertTrue(show.isReadOnly(), "Show information should be read-only for the customer");
}
```

## 5. Implementation

- **Artifacts used/created:**
  - **H2 Database:** Stores show information, including figures, drone models, duration, location, and status.
  - **Java:** Used for implementing the logic to fetch and display show details.
  - **Entities and Value Objects:**
    - **Show:** Represents a show with its details (ID, number of drones, duration, location, figures, drone models, status).
    - **Figure:** Represents a figure included in the show.
    - **DroneModel:** Represents a drone model used in the show.
    - **Duration, Location:** Value objects for show duration and location.

- **Show Repository:** Handles retrieval of show data from the database.
- **Show Service:** Provides methods to fetch show details by ID or selection.
- **Read-Only View:** Ensures customers can only view (not modify) show information.
- **Integration:** Connects the customer portal UI to the backend service for displaying show details.

## 6. Integration/Demonstration

- **Backend Integration:**  
  The backend service exposes endpoints for retrieving show details by ID or selection. These endpoints are secured to ensure only authenticated customers can access their own show information.

- **Frontend Demonstration:**  
  The customer portal UI provides a section where customers can view a list of their past and scheduled shows. Upon selecting a show, the UI fetches and displays the show details (ID, number of drones, duration, location, figures, drone models, status) in a read-only format.

- **Testing:**  
  Automated unit and integration tests verify that show details are correctly retrieved and displayed, and that customers cannot modify the information. Manual testing in the UI confirms the correct flow and data presentation.

- **Example Scenario:**  
  A customer logs in, navigates to their order history, selects a show, and views all relevant details as specified in the requirements.

## 7. Observations

*none*