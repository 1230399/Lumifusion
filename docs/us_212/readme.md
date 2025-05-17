# US212 - Disable/Enable Users

## 1. Context

Administrators must be able to manage user access by enabling or disabling user accounts.

### 1.1 List of Issues

**GitHub Codes**: #12

## 2. Requirements

**US212**  
As Administrator, I want to be able to disable/enable users of the backoffice.

### Acceptance Criteria:

- **US212.1:** Admin can disable any user, preventing them from accessing the system.
- **US212.2:** Admin can re-enable a previously disabled user.
- **US212.3:** Disabled users are not allowed to authenticate or perform any actions.

### Dependencies/References:

- US210 (Authentication)
- US211 (User Registration)
- User status field (`ENABLED`, `DISABLED`)

## 3. Analysis

This feature improves security and operational flexibility. Disabling users allows control over access without deleting records.

![Use Case Diagram](use-212.svg "Disable/Enable User")

## 4. Design

### 4.1 Realization

![Class Diagram](class-diagram-212.svg)

![Sequence Diagram](sequence-diagram-212.svg)

### 4.2 Applied Patterns

- **Aggregate Root (User)**: To encapsulate user and its roles.
- **Repository Pattern**: To update and retrieve User instances.
- **Entity**: To represent the user entity.

### 4.3 Acceptance Tests

**Test 1:** *Verifies disable/enable function * -- Acceptance Criteria: US212.1

```java

@BeforeEach
    void setUp() {
        System.setOut(new PrintStream(outputStreamCaptor));
        mockRepository = new MockUserRepository();
        // Usar reflexão para substituir o repositório no controlador
        controller = new UserManagementController() {
            {
                try {
                    java.lang.reflect.Field field = UserManagementController.class.getDeclaredField("userRepository");
                    field.setAccessible(true);
                    field.set(this, mockRepository);
                } catch (Exception e) {
                    throw new RuntimeException("Failed to set mock repository", e);
                }
            }
        };
    }

@Test
void testEnableUser() {
        User user = createTestUser("test@example.com", "Test", "User", "+1", "123456789", Role.DRONE_TECH);
        user.setId(1L);
        user.disable();
        assertFalse(user.isActive());
        mockRepository.addUsers(Arrays.asList(user));

        boolean result = controller.enableUser(1L);

        assertTrue(result);
        assertTrue(user.isActive());
        assertTrue(mockRepository.wasUpdateCalled());

        assertFalse(controller.enableUser(99L));
}

@Test
void testDisableUserSuccess() {
        User admin1 = createTestUser("admin1@example.com", "Admin", "User", "+1", "123456789", Role.ADMIN);
        admin1.setId(1L);
        User admin2 = createTestUser("admin2@example.com", "Admin", "User", "+1", "987654321", Role.ADMIN);
        admin2.setId(2L);
        mockRepository.addUsers(Arrays.asList(admin1, admin2));

        boolean result = controller.disableUser(1L);

        assertTrue(result);
        assertFalse(admin1.isActive());
        assertTrue(mockRepository.wasUpdateCalled());
    }
````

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
  The functionality is verified through automated unit and integration tests, ensuring that admins can disable/enable users.

- **Practical Testing in the GUI:**  
  The feature is also tested in the application's graphical user interface, in user menu have disable and enable user options.

## 7. Observations

*none*