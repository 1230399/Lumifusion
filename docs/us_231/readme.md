
# US231: List Public Figures in Catalog

## 1. Context

This user story enables CRM Collaborators to view all public figures available in the Shodrone catalog. This functionality is critical during the show request proposal process, as it allows collaborators to select appropriate figures from the catalog to include in customer shows.

According to the domain model, a figure has attributes including a code, description, version, and optionally a client (for exclusive figures). Public figures are those that are not marked as exclusive to a specific client and are currently active (not decommissioned).

### 1.1 Issues and Clarifications

**Analysis Issues:**
- Determination of what constitutes a "public" figure (resolved: figures not exclusive to a specific client)
- Handling of figure versions (resolved: show all active versions)
- Need for pagination in the listing (resolved: implement for future scalability)
- Figure statuses to consider (resolved: exclude decommissioned figures)

**Design Issues:**
- Data structure for figure representation (resolved: create FigureDTO with essential attributes)
- Repository query design for efficient filtering (resolved: query by public status and active status)
- Integration with authorization system (resolved: ensure only CRM Collaborators can access)

## 2. Requirements

### Primary Requirement
As a CRM Collaborator, I want to list all public figures in the catalogue so that I can select them during a show request proposal.

### Acceptance Criteria
- **US231.1**: Only figures that are not exclusive to specific clients (public) should be listed.
- **US231.2**: Decommissioned figures must not be included in the listing.
- **US231.3**: The listing should display essential information for each figure: code, description, version, category.
- **US231.4**: The listing should be accessible from the show request creation screen.

### Dependencies
- Related to US233 (Add Figure to catalog) which provides the figures to be listed
- Related to US234 (Decommission Figure) which affects which figures appear in the list
- Required for US230 (Register Show Request) and US312 (Add figures to a proposal) in future implementation

## 3. Analysis

A figure in the Shodrone system is considered "public" when it is not created exclusively for a specific client. According to the project requirements, figures have the following key attributes:

- Code (unique identifier)
- Description
- Version
- Client (null for public figures, specific client for exclusive figures)
- Designer (who created the figure)
- DSL code and version
- Categories and keywords for classification

For this user story, we need to:
1. Query the figure repository for all figures where:
    - Client attribute is null (indicating it's not exclusive)
    - Status is not decommissioned
2. Return a list of these figures with their key attributes
3. Present the information in a usable format for the CRM Collaborator

## 4. Design

### 4.1 Class Diagram

   
![class-diagram-231.svg](class-diagram-231.svg)

### 4.2 Sequence Diagram

![sequence-diagram-231.svg](sequence-diagram-231.svg)



### 4.3 Repository Query

```
```

### 4.4 Acceptance Tests

```java
@Test
void shouldListOnlyPublicFigures() {
    
}

@Test
void shouldExcludeDecommissionedFigures() {
    
}
```

## 5. Implementation

The implementation follows the design outlined above. The service layer handles the business logic of retrieving public figures:

```java

```

The controller exposes this functionality via a REST endpoint:

```
```

## 6. Integration/Demonstration

This user story was implemented as a backend REST API endpoint and integrated with the frontend show request creation screen. When a CRM Collaborator initiates the creation of a show request, they can view the list of available public figures to select from.

The figures are displayed in a scrollable list with key information (code, description, category) visible. The user can select figures from this list to add to the show request.

## 7. Observations

- For future improvements, pagination should be implemented to handle large numbers of figures efficiently.
- The listing could be enhanced with thumbnail previews of figures.
- Performance optimization may be needed if the catalog grows very large.