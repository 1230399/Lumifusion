## US 316 – Send Show Proposal to the Customer

### 1. Context

As a **CRM Collaborator**, I want to send the show proposal to the customer. The proposal should be a properly formatted document containing the show details and a link to a video preview, generated using the correct plugin.

### 2. Requirements

- **Objective:**  
  Send a complete show proposal to the customer that includes all required show details and a video preview link.

- **Acceptance Criteria:**
    - **SPC.1:** The proposal must include all relevant show details (e.g., date, location, artists, etc.).
    - **SPC.2:** The proposal must include a link to the video preview.
    - **SPC.3:** The generated document must be in a format supported by the system.
    - **SPC.4:** The document generation must utilize the configured document generation plugin.

- **Dependencies/References:**
    - A configured document generation plugin.
    - Supported file formats defined by the system.

### 3. Analysis
![use-316.svg](use-316.svg)

The analysis involves identifying the necessary data for the show proposal and the mechanism to generate the final document. It is essential to ensure that the integration between the data layer (which stores the show details) and the service that generates the proposal using the correct plugin is properly implemented.

### 4. Design
![US316_ClassDiagram_ExactCode.svg](US316_ClassDiagram_ExactCode.svg)
![US316_SendProposal_ExactCode.svg](US316_SendProposal_ExactCode.svg)
#### 4.1. Realization

The design envisions:
- A service layer that composes the show details and calls the appropriate document generation plugin.
- A user interface through which the CRM Collaborator initiates the proposal sending process.

#### 4.2. Applied Patterns

- **Service:** Responsible for generating the proposal document using the corresponding plugin.
- **Aggregate Pattern:** Groups the show details with the final generated proposal.
- **Entity/Value Object:** Treats the show details as entities and the proposal document as a value object.

#### 4.3. Acceptance Tests

> **Test 1:** Verifies that the generated proposal includes the show details and the video link.

```java
@Test
public void shouldGenerateProposalWithShowDetailsAndVideoLink() {
    // Arrange: Configure the show details and the correct plugin.
    
    // Act: Execute the method that generates the proposal.
    
    // Assert: Verify that the proposal contains the show details and the video link.
    assertTrue(proposal.contains("show details"));
    assertTrue(proposal.contains("video link"));
}
```
### 5. Implementation
Artifacts used/created:

Java classes responsible for generating and sending the proposal.

Document generation plugin.

Document formatting module.

Commit Codes: Refer to the relevant commit identifier in your version control system.

### 6. Integration/Demonstration
Integration is validated by sending an actual show proposal and verifying its content through functional tests.

A practical demonstration involves generating the document with correct data and confirming its delivery to the customer.

### 7. Observations
Ensure the robustness of the document generation plugin to accommodate future format enhancements.

Consider supporting internationalization if the application serves customers in multiple regions.