# US 101 - Technical constraints

## 1. Context

*The project's technical constraints and decisions.*

### 1.1 List of issues

*Not applicable*

## 2. Requirements

**US 101**
As a Project Manager, I want the team to follow the technical constraints and concerns of the project.

### Acceptance Criteria:
- **US101.1** The development process must follow Scrum, with weekly meetings with the Scrum Master.
- **US101.2** All project documentation must be stored in the repository, following Markdown format and UML notation where applicable.
- **US101.3** Test-driven development (TDD) must be adopted as the primary development approach.
- **US101.4** All source code and documentation must be versioned in a GitHub repository.
- **US101.5** The repository must support continuous integration with nightly builds and metric publishing.
- **US101.6** The solution must include scripts for deployment on both Linux and Windows systems.
- **US101.7** The system must support both in-memory and relational database persistence.
- **US101.8** Authentication and authorization mechanisms must be implemented for all functionalities.
- **US101.9** The system must be developed primarily in Java.
- **US101.10** Network socket APIs should support either a new application protocol or an existing one (e.g., HTTP).
- **US101.11** The system must use ANTLR for high-level language parsing and validation.
- **US101.12** The simulation system in Sprint 3 must follow the specified multithreading and synchronization constraints.

### Dependencies/References:

*Not applicable*

## 3. Analysis

- The team analyzed the NFRs to understand their implications on the development process.
- The main challenge is ensuring compliance with all constraints while maintaining flexibility in implementation.
- A comparison between different tools and frameworks was conducted to ensure compatibility with the project's technical requirements.

## 4. Design

### 4.1. Realization

- The realization of this requirement involves implementing processes and tools that enforce the technical constraints.

### 4.3. Applied Patterns

*Not applicable*

### 4.4. Acceptance Tests

- Verify that all technical constraints are documented and followed.
- Validate that CI/CD pipelines execute successfully.
- Ensure that all source code is committed to the GitHub repository.
- Check that the system supports both in-memory and relational database persistence.
- Test authentication and authorization mechanisms.

## 5. Implementation

- The team will set up GitHub repositories with appropriate branching strategies.
- CI/CD pipelines will be configured for automatic builds and testing.
- TDD will be applied from the beginning of the implementation.
- Scripts for deployment on Linux and Windows will be created.
- Authentication and authorization mechanisms will be implemented early in development.

## 6. Integration/Demonstration

*Not applicable*

## 7. Observations

*Not applicable*