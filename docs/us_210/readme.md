# US210 - Authentication and Authorization

## 1. Context

*The system must support authentication and authorization mechanisms for all users and functionalities.*

### 1.1 List of issues

**Github codes**: #10

## 2. Requirements

**US210**
As a Project Manager, I want the system to support and apply authentication and authorization for all its users and
functionalities.

### Acceptance Criteria:

- **US210.1:** The system must authenticate users before granting access.
- **US210.2:** Different system functionalities must be accessible based on user roles.
- **US210.3:** The system must maintain security across all interfaces.

### Dependencies/References:

- User management system
- H2 database configuration
- Role-based access control

## 3. Analysis

*This feature establishes the foundation for securing the system by ensuring that only authenticated users with
appropriate permissions can access specific functionalities.*

![Use Case Diagram](use-210.svg "Use Case Diagram")

The authentication and authorization system encompasses:

- User authentication (login/logout)
- Role-based access control
- Permission verification for system functions

## 4. Design

### 4.1. Realization

![Class Diagram](class-diagram-210.svg "Class Diagram")

![Sequence Diagram](sequence-diagram-210.svg "Sequence Diagram")

### 4.2. Applied Patterns

- **Repository Pattern:** Abstracts data access operations for user information.
- **Facade Pattern:** Simplifies the authentication and authorization interface.
- **Singleton Pattern:** Ensures a single instance of authentication service.
- **Factory Pattern:** Creates appropriate authorization validators based on context.
- **Decorator Pattern:** Adds authorization checks to controller methods.

### 4.3. Acceptance Tests

**Test 1:** *Verifies that unauthenticated users cannot access protected resources*

```java

@Test(expected = ForbiddenException.class)
public void ensureUserWithoutRoleCannotAccessUnauthorizedFunction() {
    // Test code
}
```

## 5. Implementation

- **Artifacts used/created:** Spring Security, JWT for token-based authentication, H2 database, User entity, Role entity,
- **Permission entity**
- **Commit codes:** #abc123

## 6. Integration/Demonstration

- Implemented Spring Security framework for authentication and authorization
- Created secured endpoints that verify user roles before processing requests
- Demonstrated access control by attempting to access restricted endpoints with different user roles

## 7. Observations
- The authentication mechanism is token-based, which provides stateless authentication suitable for scalable applications. 
- JWT tokens are used for carrying user identity and role information.