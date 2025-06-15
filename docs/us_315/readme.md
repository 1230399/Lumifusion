# US315 - Add video of simulation to the proposal

## 1. Context

*CRM Collaborators can associate a simulation video to a show proposal, allowing customers to preview the show.*

### 1.1 List of issues

**GitHub codes**: #61

## 2. Requirements

**US315**  
As a **CRM Collaborator**, I want to add a video of the simulated show to a proposal, so the **customer** can have a preview of the show.

### Acceptance Criteria

- **US315.1:** A video (via URL or embedded file) can be added to a show proposal.
- **US315.2:** Only CRM collaborators can perform this operation.
- **US315.3:** The proposal is updated with the new video information.

### Dependencies/References

- ShowProposal domain entity  
- CRM role permissions  
- H2 database configured

## 3. Analysis

This section includes supporting diagrams/artifacts (such as domain model; use case diagrams, etc.)

### Domain Insight

The `ShowProposal` class contains a field of type `Video`, which encapsulates the simulated show video. This field is updated through a specific action triggered by the CRM collaborator.

### Sequence

When the collaborator requests to update the video, the system:

1. Fetches the proposal by ID  
2. Updates the video field  
3. Persists the updated proposal

![Excerpt from the domain model](use-315.svg "Excerpt from the domain model")

## 4. Design

### 4.1. Realization

#### Class Diagram

The relevant components are:

- `ShowProposalController`: orchestrates the update process  
- `ShowProposalRepository`: accesses the proposal data  
- `ShowProposal`: contains the `Video` field that is updated

![Class Diagram](class-diagram-315.svg "Class Diagram")

#### Sequence Diagram

Illustrates the flow from UI to the repository and the update of the `ShowProposal`.

![Sequence Diagram](sequence-diagram-315.svg "Sequence Diagram")

---

### 4.2. Applied Patterns

- **Aggregate Pattern:** `ShowProposal` encapsulates related data (e.g., `Video`) as a consistent unit  
- **Ubiquitous Language:** Terms like *proposal*, *simulation*, *video*, and *CRM collaborator* are consistently applied  
- **Entity:** `ShowProposal` has identity and a lifecycle  
- **Value Object:** `Video` represents an immutable video link or resource  
- **Service:** `ShowProposalController` acts as an application service coordinating the update  

---

### 4.3. Acceptance Tests

**Test 1:** *Verifies that a video URL can be successfully added to a ShowProposal.*  
Acceptance Criteria: **US315.1, US315.3**

```java
@Test
    void ensureVideoCanBeAssigned() {
        // Arrange
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);
        Video newVideo = new Video("example.com/new-video");

        // Act
        proposal.assignVideo(newVideo);

        // Assert
        assertEquals(newVideo, proposal.getVideo());
    }
```

## 5. Implementation

- **Artifacts used/created:**  
  - `ShowProposalController` (service layer)  
  - `ShowProposalRepository` (persistence layer)  
  - `Video` value object (domain layer)  
  - Integration with H2 database for testing and persistence  
---

## 6. Integration/Demonstration

- Feature tested using CRM frontend interface  
- Simulation video URL field added to the `ShowProposal` UI view  
- When a CRM user selects a proposal and provides a video URL, the video is saved and appears in the detail view of the proposal  
- Backend interaction follows the expected sequence (findById → update → save)  
- Verified that the video is retrievable through `ShowProposalDTO` via the `ShowProposalMapper`

---

## 7. Observations

- Only URLs are supported at this stage; uploading video files is out of scope  
---
