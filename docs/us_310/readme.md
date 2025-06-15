# US310 - Create Show Proposal

## 1. Context

*CRM Collaborators can start the process of creating a show proposal so that we can reply to the customer.*

### 1.1 List of issues

**Github codes**: #59

## 2. Requirements

**US310**  
As a CRM Collaborator, I want to start the process for creating a show proposal so that we can reply to the customer.  
The show proposal includes the total number of drones to be used in the show.  
Currently, all figures in a show must use all drones.  
The show proposal must follow a predefined template.

### Acceptance Criteria:
- **US310.1:** CRM can initiate a show proposal for a customer.
- **US310.2:** The show proposal includes the number of drones to be used in the show.
- **US310.3:** Proposal must follow a predefined template.

### Dependencies/References:

- The show request profile.
- H2 database configured.

## 3. Analysis

*This section should also include supporting diagrams/artifacts (such as domain model; use case diagrams, etc.),*

![Excerpt from the domain model](use-310.svg "Excerpt from the domain model")

## 4. Design

### 4.1. Realization

![Class Diagram](class-diagram-310.svg "Class Diagram")

![Sequence Diagram](sequence-diagram-310.svg "Sequence Diagram")

### 4.2. Applied Patterns
- **Aggregate Pattern:** Organizes related entities to maintain consistency.
- **Ubiquitous Language:** Ensures consistent terminology across the design and implementation.
- **Entity:** Represents concepts with a distinct identity and lifecycle.
- **Value Object:** Represents immutable, descriptive concepts without identity.
- **Service:** Coordinates tasks that don't naturally belong to any entity or value object.

### 4.3. Acceptance Tests

**Test 1:** *Verifies that it is not possible to create a show proposal without a template*

```
@Test
    public void ensureShowProposalRequiresTemplate() {
        // Arrange
        ShowProposalIdentifier identifier = new ShowProposalIdentifier("SP-001");
        Customer customer = new Customer();
        NumberOfDrones numberOfDrones = new NumberOfDrones(10);
        Schedule schedule = new Schedule(java.time.LocalDate.now(), java.time.LocalTime.NOON);
        Duration duration = new Duration(60);
        Price price = new Price(500.0);
        Geolocation location = new Geolocation(41.0, -8.0);
        Plugin plugin = new Plugin();

        ShowRequest showRequest = new ShowRequest(
                new ShowRequestIdentifier("SR-001"),
                customer,
                numberOfDrones,
                duration,
                schedule,
                location,
                java.util.Collections.emptyList(),
                new Description("desc"),
                false,
                null
        );

        // Act & Assert: Should throw IllegalArgumentException because template is null
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, null, plugin)
        );

        assertTrue(exception.getMessage().contains("Proposal must include request, drones, schedule and template"));
    }
```

## 5. Implementation

- **Artifacts used/created:** H2, Java, ShowProposal class, ShowRequest class, ...

## 6. Integration/Demonstration

- Created a show proposal using the UI flow with H2 database.
- Java testing.

## 7. Observations

*none*