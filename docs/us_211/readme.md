# US211 - Register Users

## 1. Context

The system must allow administrators to register new backoffice users, both manually and via a bootstrap process.

### 1.1 List of Issues

**GitHub Codes**: #11

## 2. Requirements

**US211**  
As Administrator, I want to be able to register users of the backoffice. This must also be achieved by a bootstrap
process.

### Acceptance Criteria:

- **US211.1:** It must be possible to manually register users.
- **US211.2:** It must be possible to register users through a bootstrap process.
- **US211.3:** A registered user must have a valid email (from the Shodrone domain), name, phone number, and one or more
  roles.

### Dependencies/References:

- US210 (Authentication and Authorization)
- H2/relational DB
- Bootstrap mechanisms

## 3. Analysis

This functionality supports system user provisioning. It ensures that all backoffice users are created through a
controlled process. A bootstrap script should allow the setup of initial users when the system is deployed.

![Use Case Diagram](use-211.svg "Use Case Diagram")

Relevant concepts:

- User entity
- Role enumeration

## 4. Design

### 4.1 Realization

![Class Diagram](class-diagram-211.svg "Class Diagram")

![Sequence Diagram](sequence-diagram-211.svg "User Registration")

### 4.2 Applied Patterns

- **Aggregate Root (User)**: To encapsulate user and its roles.
- **Factory Pattern**: For creating valid User objects with roles.
- **Repository Pattern**: To store and retrieve User instances.
- **DTO Pattern**: To support data transfer in the UI/API layer.

### 4.3 Acceptance Tests

**Test 1:** *Verifies registration manually * -- Acceptance Criteria: US211.1

```java

@BeforeEach
void setup() {
    authController.login(new Email("admin@shodrone.com"), "securePassword123!");
}

@Test
void testSuccessfulUserRegistration() {
    UserManagementController ctrl = new UserManagementController();
    User newUser = ctrl.createUser("Passw0rd!", "user1@shodrone.com", "Alice", "Smith", "912345678", List.of(Role.CRM_COLLABORATOR));
    assertNotNull(newUser);
    assertEquals("user1@shodrone.com", newUser.getEmail().toString());
}
````
**Test 2:** *Verifies bootstrap creation * -- Acceptance Criteria: US211.2


````java

@Test
void testBootstrapUserCreation() {
    Bootstrapper bootstrapper = new UserBootstrapper();
    bootstrapper.execute(); // Assumes user data is inside the script/config
    User user = userRepository.findByEmail(new Email("admin@shodrone.com")).orElseThrow();
    assertTrue(user.hasRole(Role.ADMIN));
}
````

**Test 3:** *Verifies Domain for Users * -- Acceptance Criteria: US211.3

````java 

@Test
public void test_creating_email_with_domain() {
    String email = "user1@shodrone.com";
    Email email1 = new Email(email, true);
    assertEquals(email, email1.getEmail());
    assertEquals("shodrone.com", email1.getDomain());
}


@Test
public void test_creating_email_with_domain_fail() {

    String nonCompanyEmail = "user@gmail.com";
    boolean fromDomain = true;

    IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> new Email(nonCompanyEmail, fromDomain)
    );

    assertTrue(exception.getMessage().contains("Email must use the company domain"));

}

````

## 5. Implementation

- **Artifacts used/created:**
    - **H2 Database:** For persistent storage of User  data.
    - **Java:** Implementation language for domain and persistence logic.
    - **Entities and Values:**
        - **User**
        - **Role**
    - **Supporting Value Objects:** `Name`, `Password`, `Email`, `PhoneNumber`.

## 6. Integration/Demonstration

- **Java Testing:**  
  The functionality is verified through automated unit and integration tests, ensuring that authentication and
  authorization for all user as specified.

- **Practical Testing in the GUI:**  
  The feature is also tested in the application's graphical user interface, using a variety of user roles and scenarios.
  With a login page and different menus for each role.

## 7. Observations

*none*