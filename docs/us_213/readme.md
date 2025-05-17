# US213 - List Users

## 1. Context

Administrators need visibility over the list of users registered in the system to monitor access and control permissions effectively.

### 1.1 List of Issues

**GitHub Codes**: #13

## 2. Requirements

**US213**  
As Administrator, I want to be able to list the users of the backoffice, including their status.

### Acceptance Criteria:

- **US213.1:** Admin can retrieve a list of all users in the system.
- **US213.2:** Each listed user must include their email, full name, assigned roles, and status (enabled/disabled).
- **US213.3:** Only administrators can perform this action.

### Dependencies/References:

- US211 (User Registration)
- US212 (Disable/Enable Users)
- User entity and repository

## 3. Analysis

This feature ensures transparency and allows administrators to audit the current system access. It complements the user management suite, enabling easier control and decision-making for user role or status updates.

![Use Case Diagram](use-213.svg "List Users")

## 4. Design

### 4.1 Realization

![Class Diagram](class-diagram-213.svg)

![Sequence Diagram](sequence-diagram-213.svg)

### 4.2 Applied Patterns

- **Repository Pattern:** To retrieve the user data from persistence.
- **DTO (Data Transfer Object):** To present concise, readable user information to the interface.

### 4.3 Acceptance Tests

- **Note**: There is no domain test to test the "list users" feature, as it is a straightforward retrieval of data.


### 5. Implementation

- **Artifacts used/created:**
    - **H2 Database:** For persistent storage of User data.
    - **Java:** Implementation language for domain and persistence logic.
    - **Entities and Values:**
        - **User**
        - **Role**
    - **Supporting Value Objects:** `Name`, `Password`, `Email`, `PhoneNumber`.

### 6. Integration/Demonstration
- **Java Testing:**  
  The functionality is verified through automated unit and integration tests, ensuring that all users are retrieved correctly.

- **Practical Testing in the GUI:**  
  The feature is also tested in the application's graphical user interface, in user menu have a table with .

## 7. Observations

*none*