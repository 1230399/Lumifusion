# US316 - Send show proposal to the customer

## 1. Context

*As a CRM Collaborator, I want to send the show proposal to the customer.*

### 1.1 List of issues

**GitHub codes:** #316

## 2. Requirements

**Prerequisites:**
- Proposal must be tested and validated.
- Template must be configured and available.

### Acceptance Criteria:
- Proposal is formatted with the registered template.
- A video link must be included in the proposal.
- Only validated proposals can be sent.
- Sent proposals are stored and trackable.

### Dependencies/References:
- US318 (template)
- US315 (video)
- Proposal state machine

## 3. Analysis

Proposal is finalized and then emailed or made available via portal for customer download.
![use-316.svg](use-316.svg)
## 4. Design

### 4.1. Realization

![US316_ClassDiagram_ExactCode.svg](US316_ClassDiagram_ExactCode.svg)

![sequence-diagram-316.svg](sequence-diagram-316.svg)


### 4.2. Applied Patterns
- **Builder Pattern:** For document generation.
- **Service:** ProposalDispatchService.

### 4.3. Acceptance Tests

**Test 1:** *Ensure proposal not sent if not validated*  
Acceptance Criteria: US316

```java
@Test(expected = InvalidProposalStateException.class)
public void cannotSendInvalidProposal() {
    dispatchService.send(proposalNotValidated);
}

