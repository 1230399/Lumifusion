# US317 - Show request

## 1. Context

*CRM Collaborators must be able to mark a show proposal as accepted after it has been accepted by a Customer
Representative.*

### 1.1 List of issues

**Github codes**: #64

## 2. Requirements

**US 317**
As a CRM Collaborator, I want to mark the proposal as accepted by the customer after it has been accepted by a Customer
Representative in the Customer App.

### Acceptance Criteria:

- **US317.1:** The proposal can only be marked as accepted if its current status is “PENDING”.
- **US317.2:** The CRM Collaborator must confirm the acceptance manually.
- **US317.3:** Once marked as accepted, the proposal status transitions to “ACCEPTED”.
- **US317.4:** The proposal cannot be modified after acceptance.

### Dependencies/References:

- Show proposal.
- CRM Collaborator.
- Customer App (external trigger).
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


```java

@Test
 void ensureProposalCannotBeEditedWhenApproved() {
   // Arrange
   ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);
   proposal.approveProposal();

   // Act & Assert
   assertThrows(IllegalArgumentException.class, () -> proposal.addDroneModel(List.of(new DroneModelQuantity(droneModel, 5))));
   assertThrows(IllegalArgumentException.class, () -> proposal.addFigure(List.of(new AssociatedFigure(droneModel, "LED", createValidFigure("FG-12345678", "Test"), 0))));
 }

@Test
 void ensureProposalCannotBeEditedWhenNotApproved() {
   // Arrange
   ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);
   proposal.rejectProposal("Not suitable");
   // Act & Assert
   assertThrows(IllegalArgumentException.class, () -> proposal.addDroneModel(List.of(new DroneModelQuantity(droneModel, 5))));
   assertThrows(IllegalArgumentException.class, () -> proposal.addFigure(List.of(new AssociatedFigure(droneModel, "LED", createValidFigure("FG-12345678", "Test"), 0))));
 }

@Test
void ensureAllStatusTransitionsWork() {
    // Arrange
    ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);

    // Test all status transitions
    assertEquals(ProposalStatus.NOT_SIMULATED, proposal.getProposalStatus());

    proposal.simulateProposalApproved();
    assertEquals(ProposalStatus.SIMULATION_APPROVED, proposal.getProposalStatus());

    proposal.markAsSent();
    assertEquals(ProposalStatus.SENT, proposal.getProposalStatus());

    proposal.customerApproval();
    assertEquals(ProposalStatus.CUSTOMER_APPROVED, proposal.getProposalStatus());

    proposal.approveProposal();
    assertEquals(ProposalStatus.APPROVED, proposal.getProposalStatus());
}

@Test
void ensureAlternativeStatusTransitionsWork() {
    // Arrange
    ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);

    // Test rejection paths
    proposal.simulateProposalRejected();
    assertEquals(ProposalStatus.SIMULATION_FAILED, proposal.getProposalStatus());

    // Reset to test other path
    proposal.markAsNotSimulated();
    assertEquals(ProposalStatus.NOT_SIMULATED, proposal.getProposalStatus());

    proposal.rejectProposal("Customer changed mind");
    assertEquals(ProposalStatus.NOT_APPROVED, proposal.getProposalStatus());
    assertEquals("Customer changed mind", proposal.getRejectionReason());
}


@Test
void ensureProposalCannotBeEditedWhenSent() {
    // Arrange
    ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);
    proposal.simulateProposalApproved();
    proposal.markAsSent();

    // Act & Assert
    assertThrows(IllegalArgumentException.class, () -> proposal.assignVideo(new Video("new-video")));
    assertThrows(IllegalArgumentException.class, () -> proposal.assignSimulationReport(new SimulationReport("report")));
    assertThrows(IllegalArgumentException.class, () -> proposal.updateShowDSL(new DSLCode("code")));
    assertThrows(IllegalArgumentException.class, () -> proposal.addDroneModel(List.of(new DroneModelQuantity(droneModel, 5))));
    assertThrows(IllegalArgumentException.class, () -> proposal.clearAllDroneModelQuantities());
    assertThrows(IllegalArgumentException.class, () -> proposal.addFigure(List.of(new AssociatedFigure(droneModel, "LED", createValidFigure("FG-12345678", "Test"), 0))));
}

@Test
void ensureProposalCannotBeEditedWhenCustomerApproved() {
    // Arrange
    ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);
    proposal.customerApproval();

    // Act & Assert
    assertThrows(IllegalArgumentException.class, () -> proposal.addDroneModel(List.of(new DroneModelQuantity(droneModel, 5))));
    assertThrows(IllegalArgumentException.class, () -> proposal.addFigure(List.of(new AssociatedFigure(droneModel, "LED", createValidFigure("FG-12345678", "Test"), 0))));
}

@Test
void ensureProposalCannotBeEditedWhenApproved() {
    // Arrange
    ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);
    proposal.approveProposal();

    // Act & Assert
    assertThrows(IllegalArgumentException.class, () -> proposal.addDroneModel(List.of(new DroneModelQuantity(droneModel, 5))));
    assertThrows(IllegalArgumentException.class, () -> proposal.addFigure(List.of(new AssociatedFigure(droneModel, "LED", createValidFigure("FG-12345678", "Test"), 0))));
}

@Test
void ensureProposalCannotBeEditedWhenNotApproved() {
    // Arrange
    ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);
    proposal.rejectProposal("Not suitable");

    // Act & Assert
    assertThrows(IllegalArgumentException.class, () -> proposal.addDroneModel(List.of(new DroneModelQuantity(droneModel, 5))));
    assertThrows(IllegalArgumentException.class, () -> proposal.addFigure(List.of(new AssociatedFigure(droneModel, "LED", createValidFigure("FG-12345678", "Test"), 0))));
}

@Test
void ensureProposalGoesToApprovedStatus() {
    // Arrange
    ShowProposal proposal = someValidProposal();

    // Act
    proposal.approveProposal();

    // Assert
    assertEquals(ProposalStatus.APPROVED, proposal.getProposalStatus());
}

@Test
void ensureProposalCanBeRejectedWithReason() {
    // Arrange
    ShowProposal proposal = someValidProposal();

    // Act
    proposal.rejectProposal("Client not interested");

    // Assert
    assertEquals(ProposalStatus.NOT_APPROVED, proposal.getProposalStatus());
    assertEquals("Client not interested", proposal.getRejectionReason());
}

```

## 5. Implementation

- **Artifacts used/created:**
    - **H2 Database:** For persistent storage of show proposals.
    - **Java:** Implementation language for domain and persistence logic.
    - **Entities and Values:**
        - **ShowProposal**
        - **ProposalStatus**

## 6. Integration/Demonstration

- **Java Testing:**  
  The functionality is verified through automated unit and integration tests.

- **Practical Testing in the GUI:**  
  The feature is also tested in the application's graphical user interface, confirming that CRM collaborators can mark
  proposals as accepted only when allowed by the business rules.

## 7. Observations

*none*