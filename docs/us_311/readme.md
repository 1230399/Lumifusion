# US311 - Add drones to a proposal

## 1. Context

*CRM Collaborators must be able to configure the drone models for a show proposal.*

### 1.1 List of issues

**Github codes**: #81

## 2. Requirements

**US 311**  
As a CRM Collaborator, I want to configure the list of drone models (number of drones and model) of a show proposal.

### Acceptance Criteria:
- **US311.1:** CRM Collaborator can select one or more drone models from the list of active drones in the inventory.
- **US311.2:** For each model, the number of drones in the proposal must not exceed the number of active drones of that model in the inventory.
- **US311.3:** There is no need to check if the drones are used in another show on the same date.

### Dependencies/References:

- Drone inventory.
- Show proposal.
- Drone model.
- H2 database configured.

## 3. Analysis

A proposta de espetáculo (`ShowProposal`) agrega uma lista de `DroneModelQuantity`, cada um associando um modelo de drone e uma quantidade. O sistema valida que a soma das quantidades não excede o número de drones disponíveis e que cada quantidade é positiva. Não há validação de conflito de datas.

![Excerpt from the domain model](use-01.svg "Excerpt from the domain model")

## 4. Design

### 4.1. Realization

O design utiliza o padrão de agregação para garantir a consistência dos modelos e quantidades de drones associados à proposta.

![Class Diagram](class-diagram-01.svg "Class Diagram")

![Sequence Diagram](sequence-diagram-01.svg "Sequence Diagram")

### 4.2. Applied Patterns
- **Aggregate Pattern:** Organizes related entities to maintain consistency.
- **Ubiquitous Language:** Ensures consistent terminology across the design and implementation.
- **Entity:** Represents concepts with a distinct identity and lifecycle.
- **Value Object:** Represents immutable, descriptive concepts without identity.
- **Service:** Coordinates tasks that don't naturally belong to any entity or value object.

### 4.3. Acceptance Tests

**Test 1:** *Verify all the inputed data.*

```java
@Test
void constructor_ValidParameters_ShouldCreateInstance() {
  DroneModel droneModel = new DummyDroneModel(1L);
  int quantity = 5;
  DroneModelQuantity dmq = new DroneModelQuantity(droneModel, quantity);

  assertEquals(droneModel, dmq.getDroneModel());
  assertEquals(quantity, dmq.getQuantity());
}

@Test
void constructor_NullDroneModel_ShouldThrowException() {
  IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
    new DroneModelQuantity(null, 5);
  });
  assertEquals("Invalid drone model, quantity or proposal", ex.getMessage());
}

@Test
void constructor_QuantityZeroOrLess_ShouldThrowException() {
  DroneModel droneModel = new DummyDroneModel(1L);

  IllegalArgumentException ex1 = assertThrows(IllegalArgumentException.class, () -> {
    new DroneModelQuantity(droneModel, 0);
  });
  assertEquals("Invalid drone model, quantity or proposal", ex1.getMessage());

  IllegalArgumentException ex2 = assertThrows(IllegalArgumentException.class, () -> {
    new DroneModelQuantity(droneModel, -1);
  });
  assertEquals("Invalid drone model, quantity or proposal", ex2.getMessage());
}

@Test
void getDroneModel_ShouldReturnCorrectDroneModel() {
  DroneModel droneModel = new DummyDroneModel(2L);
  DroneModelQuantity dmq = new DroneModelQuantity(droneModel, 3);

  assertSame(droneModel, dmq.getDroneModel());
}

@Test
void getQuantity_ShouldReturnCorrectQuantity() {
  DroneModel droneModel = new DummyDroneModel(3L);
  DroneModelQuantity dmq = new DroneModelQuantity(droneModel, 7);

  assertEquals(7, dmq.getQuantity());
}

@Test
void setQuantity_ValidValue_ShouldUpdateQuantity() {
  DroneModel droneModel = new DummyDroneModel(4L);
  DroneModelQuantity dmq = new DroneModelQuantity(droneModel, 2);

  dmq.setQuantity(10);
  assertEquals(10, dmq.getQuantity());
}

@Test
void setQuantity_ZeroOrNegative_ShouldThrowException() {
  DroneModel droneModel = new DummyDroneModel(5L);
  DroneModelQuantity dmq = new DroneModelQuantity(droneModel, 2);

  IllegalArgumentException ex1 = assertThrows(IllegalArgumentException.class, () -> {
    dmq.setQuantity(0);
  });
  assertEquals("Quantity must be positive", ex1.getMessage());

  IllegalArgumentException ex2 = assertThrows(IllegalArgumentException.class, () -> {
    dmq.setQuantity(-5);
  });
  assertEquals("Quantity must be positive", ex2.getMessage());
}

@Test
void testEquals_SameObject_ShouldBeTrue() {
  DroneModel droneModel = new DummyDroneModel(6L);
  DroneModelQuantity dmq = new DroneModelQuantity(droneModel, 3);

  assertEquals(dmq, dmq);
}

@Test
void testEquals_EqualObjects_ShouldBeTrue() {
  DroneModel droneModel1 = new DummyDroneModel(7L);
  DroneModel droneModel2 = new DummyDroneModel(7L);

  DroneModelQuantity dmq1 = new DroneModelQuantity(droneModel1, 4);
  DroneModelQuantity dmq2 = new DroneModelQuantity(droneModel2, 4);

  assertEquals(dmq1, dmq2);
}

@Test
void testEquals_DifferentDroneModels_ShouldBeFalse() {
  DroneModel droneModel1 = new DummyDroneModel(8L);
  DroneModel droneModel2 = new DummyDroneModel(9L);

  DroneModelQuantity dmq1 = new DroneModelQuantity(droneModel1, 4);
  DroneModelQuantity dmq2 = new DroneModelQuantity(droneModel2, 4);

  assertNotEquals(dmq1, dmq2);
}

@Test
void testEquals_DifferentQuantity_ShouldBeFalse() {
  DroneModel droneModel = new DummyDroneModel(10L);

  DroneModelQuantity dmq1 = new DroneModelQuantity(droneModel, 4);
  DroneModelQuantity dmq2 = new DroneModelQuantity(droneModel, 5);

  assertNotEquals(dmq1, dmq2);
}

@Test
void testEquals_NullOrDifferentClass_ShouldBeFalse() {
  DroneModel droneModel = new DummyDroneModel(11L);
  DroneModelQuantity dmq = new DroneModelQuantity(droneModel, 3);

  assertNotEquals(null, dmq);
  assertNotEquals("some string", dmq);
}

@Test
void testHashCode_EqualObjects_ShouldHaveSameHashCode() {
  DroneModel droneModel1 = new DummyDroneModel(12L);
  DroneModel droneModel2 = new DummyDroneModel(12L);

  DroneModelQuantity dmq1 = new DroneModelQuantity(droneModel1, 3);
  DroneModelQuantity dmq2 = new DroneModelQuantity(droneModel2, 3);

  assertEquals(dmq1.hashCode(), dmq2.hashCode());
}

@Test
void testHashCode_DifferentObjects_ShouldHaveDifferentHashCode() {
  DroneModel droneModel1 = new DummyDroneModel(13L);
  DroneModel droneModel2 = new DummyDroneModel(14L);

  DroneModelQuantity dmq1 = new DroneModelQuantity(droneModel1, 3);
  DroneModelQuantity dmq2 = new DroneModelQuantity(droneModel2, 3);

  assertNotEquals(dmq1.hashCode(), dmq2.hashCode());
}

  @Test
  void ensureCannotClearDroneModelsInApprovedState() {
    // Arrange
    ShowProposal proposal = someValidProposal();
    proposal.approveProposal();

    // Act & Assert
    assertThrows(IllegalArgumentException.class, proposal::clearAllDroneModelQuantities);
  }

  @Test
  void ensureNullDroneModelThrowsIllegalArgumentException() {
    ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);

    IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> proposal.addDroneModel(null)
    );
    assertTrue(exception.getMessage().contains("Model cannot be null and quantity must be > 0."));
  }

  @Test
  void ensureGetDroneModelQuantityMapReturnsUnmodifiableMap() {
    ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);

    DroneModelQuantity d1 = new DroneModelQuantity(droneModel, 5);
    proposal.addDroneModel(List.of(d1));

    Map<DroneModel, Integer> map = proposal.getDroneModelQuantityMap();

    assertEquals(1, map.size());
    assertEquals(5, map.get(droneModel));

    // Map should be unmodifiable
    assertThrows(UnsupportedOperationException.class, () -> map.put(droneModel, 10));
    assertThrows(UnsupportedOperationException.class, () -> map.remove(droneModel));
    assertThrows(UnsupportedOperationException.class, () -> map.clear());
  }

  @Test
  void ensureGetDroneModelsReturnsCorrectList() {
    ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);

    DroneModelQuantity d1 = new DroneModelQuantity(droneModel, 5);
    proposal.addDroneModel(List.of(d1));

    List<DroneModel> models = proposal.getDroneModels();
    assertEquals(1, models.size());
    assertEquals(droneModel, models.get(0));
  }

  @Test
  void ensureMultipleDroneModelsCanBeAdded() {
    ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);

    // Create a mutable list instead of using List.of()
    List<WindToleranceLevel> windToleranceLevels2 = new ArrayList<>();
    windToleranceLevels2.add(new WindToleranceLevel(300.0, 50.0));

    DroneModel droneModel2 = new DroneModel(
            new ModelName("DJI Phantom"),
            new Description("Professional drone"),
            new WindTolerance(windToleranceLevels2), // Use mutable list
            new DroneType("professional", "heavy duty"),
            new DroneLanguage("G4", "3.2", new Plugin())
    );

    DroneModelQuantity d1 = new DroneModelQuantity(droneModel, 3);
    DroneModelQuantity d2 = new DroneModelQuantity(droneModel2, 7);

    proposal.addDroneModel(List.of(d1, d2));

    assertEquals(2, proposal.getDroneModelQuantities().size());
    assertEquals(2, proposal.getDroneModels().size());

    Map<DroneModel, Integer> map = proposal.getDroneModelQuantityMap();
    assertEquals(3, map.get(droneModel));
    assertEquals(7, map.get(droneModel2));
  }

  @Test
  void ensureAddDroneModelAddsEntries() {
    ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);

    DroneModelQuantity d1 = new DroneModelQuantity(droneModel, 3);
    proposal.addDroneModel(List.of(d1));

    List<DroneModelQuantity> quantities = proposal.getDroneModelQuantities();
    assertEquals(1, quantities.size());
    assertEquals(d1, quantities.get(0));
  }

  @Test
  void ensureAddDroneModelNullThrowsException() {
    ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);

    IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> proposal.addDroneModel(null)
    );

    assertEquals("Model cannot be null and quantity must be > 0.", exception.getMessage());
  }

  @Test
  void ensureClearAllDroneModelQuantitiesEmptiesList() {
    ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);

    DroneModelQuantity d1 = new DroneModelQuantity(droneModel, 3);
    proposal.addDroneModel(List.of(d1));

    proposal.clearAllDroneModelQuantities();

    assertTrue(proposal.getDroneModelQuantities().isEmpty());
    assertTrue(proposal.getDroneModels().isEmpty());
    assertTrue(proposal.getDroneModelQuantityMap().isEmpty());
  }

  @Test
  void ensureGetDroneModelQuantitiesReturnsUnmodifiableList() {
    ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);

    DroneModelQuantity d1 = new DroneModelQuantity(droneModel, 3);
    proposal.addDroneModel(List.of(d1));

    List<DroneModelQuantity> quantities = proposal.getDroneModelQuantities();

    assertThrows(UnsupportedOperationException.class, () -> quantities.add(d1));
    assertThrows(UnsupportedOperationException.class, () -> quantities.remove(0));
    assertThrows(UnsupportedOperationException.class, () -> quantities.clear());
  }


@Test
void ensureMarkAsSentSetsStatus() {
  ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);
  proposal.simulateProposalApproved();
  proposal.markAsSent();

  assertEquals(ProposalStatus.SENT, proposal.getProposalStatus());
}

@Test
void ensureCustomerApprovalSetsStatus() {
  ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);

  proposal.customerApproval();

  assertEquals(ProposalStatus.CUSTOMER_APPROVED, proposal.getProposalStatus());
}

@Test
void ensureGetRejectionReasonReturnsCorrectValue() {
  ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);

  // Initially null
  assertNull(proposal.getRejectionReason());

  String reason = "Client rejected proposal";
  proposal.rejectProposal(reason);

  assertEquals(reason, proposal.getRejectionReason());
  assertEquals(ProposalStatus.NOT_APPROVED, proposal.getProposalStatus());
}

@Test
void ensureGetShowProposalIdentifierReturnsCorrectIdentifier() {
  ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);

  assertEquals(identifier, proposal.getShowProposalIdentifier());
}
```

## 5. Implementation

- **Artifacts used/created:**
  - **H2 Database:** For persistent storage of show proposals and drone inventory.
  - **Java:** Implementation language for domain and persistence logic.
  - **Entities and Values:**
    - `ShowProposal`, `DroneModel`, `DroneModelQuantity`
  - **Supporting Value Objects:** `NumberOfDrones`, `Schedule`, `Geolocation`, etc.

## 6. Integration/Demonstration

- **Java Testing:**  
  The functionality is verified through automated unit and integration tests.

- **Practical Testing in the GUI:**  
  The feature is also tested in the application's graphical user interface, confirming that CRM collaborators can configure drone models for show proposals through the provided screens and workflows.

## 7. Observations

*none*