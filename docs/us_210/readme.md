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

![Sequence Diagram](sequence-diagram-210-Authorization.svg "Sequence Diagram for Authorization")

![Sequence Diagram](sequence-diagram-210-Authentication.svg "Sequence Diagram for Authentication")

### 4.2. Applied Patterns

- **Aggregate Pattern:** Organizes related entities to maintain consistency.
- **Ubiquitous Language:** Ensures consistent terminology across the design and implementation.
- **Entity:** Represents concepts with a distinct identity and lifecycle.
- **Value Object:** Represents immutable, descriptive concepts without identity.
- **Repository Pattern:** An abstraction layer between domain model and data storage that provides collection-like
  access to domain objects.
- **Factory Pattern:** It serves to encapsulate the creation of complex objects or aggregates.

### 4.3. Acceptance Tests

**Test 1:** *Verifies authentication * -- Acceptance Criteria: US210.1

```java

@BeforeEach
void setUp() {
    UserManagementController userManagementController = new UserManagementController();
    userManagementController.createUser("validPassword123!", "validUser@shodrone.com", "John", "Doe", "123456789", List.of(Role.ADMIN));

}

@Test
void testLogoutSuccess() {
        AuthController authController = new AuthController();
        authController.login(new Email("validUser@shodrone.com"), "validPassword123!");
        boolean b;
        b = authController.isAuthenticated();
        assertTrue(b);

        authController.logout();
        b = authController.isAuthenticated();
        assertFalse(b);
}

@Test
void testGetCurrentUserWhenAuthenticated() throws UnauthorizedException {
        AuthController authController = new AuthController();
        authController.login(new Email("validUser@shodrone.com"), "validPassword123!");

        User currentUser = authController.getCurrentUser();
        assertEquals("validUser@shodrone.com", currentUser.getEmail().toString());
}


```

**Test 2:** *Verifies that a user does not have access to a restricted function* -- Acceptance Criteria: US210.2

```java
@BeforeEach
void setUp() {
        UserManagementController userManagementController = new UserManagementController();
        userManagementController.createUser("validPassword123!", "validUser@shodrone.com", "John", "Doe", "123456789", List.of(Role.ADMIN));

}

@Test
void testEnsurePermissionWithValidRole() throws UnauthorizedException {
        AuthController authController = new AuthController();
        authController.login(new Email("validUser@shodrone.com"), "validPassword123!");

        authController.ensurePermission(Role.ADMIN);
}

@Test
void testEnsurePermissionWithMultipleValidRoles() throws UnauthorizedException {
        AuthController authController = new AuthController();
        authController.login(new Email("validUser@shodrone.com"), "validPassword123!");

        authController.ensurePermission(Role.ADMIN, Role.ADMIN);
}
    

```

## 5. Implementation
- **Artifacts used/created:**  
    - **H2 Database:** For persistent storage of customer and representative data.  
    - **Java:** Implementation language for domain and persistence logic.  
    - **Entities and Values:**  
        - **User**
        - **Role**
    - **Supporting Value Objects:** `Name`, `Password`, `Email`, `PhoneNumber`.

## 6. Integration/Demonstration

- **Java Testing:**  
    The functionality is verified through automated unit and integration tests, ensuring that authentication and authorization for all user as specified.

- **Practical Testing in the GUI:**  
    The feature is also tested in the application's graphical user interface, using a variety of user roles and scenarios. With a login page and different menus for each role.

## 7. Observations

*none*