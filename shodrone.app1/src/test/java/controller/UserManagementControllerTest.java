package controller;

import domain.users.Role;
import domain.users.User;
import domain.valueObjects.Email;
import domain.valueObjects.Name;
import domain.valueObjects.Password;
import domain.valueObjects.PhoneNumber;
import domainDTO.UserDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import repository.UserRepository;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class UserManagementControllerTest {

    private UserManagementController controller;
    private MockUserRepository mockRepository;
    private final ByteArrayOutputStream outputStreamCaptor = new ByteArrayOutputStream();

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
    void testGetAllUsers() {
        // Preparar dados de teste
        User user1 = createTestUser("test1@shodrone.com", "Test", "User", "+1", "123456789", Role.CUSTOMER);
        User user2 = createTestUser("test2@shodrone.com", "Test", "User", "+1", "987654321", Role.ADMIN);
        mockRepository.addUsers(Arrays.asList(user1, user2));

        List<UserDTO> result = controller.getAllUsers();

        // Verificar resultados
        assertEquals(2, result.size());
        assertEquals("test1@shodrone.com", result.get(0).email.getEmail());
        assertEquals("test2@shodrone.com", result.get(1).email.getEmail());
    }

    @Test
    void testCreateUserSuccess() {
        boolean result = controller.createUser(
                "Password123!", "new@shodrone.com", "New", "User",
                "123456789", Arrays.asList(Role.CUSTOMER));

        assertTrue(result);
        assertEquals(1, mockRepository.findAll().size());

        User createdUser = mockRepository.findAll().get(0);
        assertEquals("new@shodrone.com", createdUser.getEmail().getEmail());
        assertTrue(createdUser.hasRole(Role.CUSTOMER));
    }

    /*@Test
        void testCreateUserWithExistingEmail() {
            User existingUser = createTestUser("existing12@shodrone.com", "Existing", "User", "+1", "123456789", Role.CRM_MANAGER);
            mockRepository.addUsers(Arrays.asList(existingUser));

            Platform.startup(() -> {});

            boolean result = controller.createUser(
                    "Password123!", "existing12@example.com", "Another", "User",
                    "987654321", Arrays.asList(Role.CRM_MANAGER));

            assertFalse(result);
            assertEquals(1, mockRepository.findAll().size()); // Nenhum utilizador adicional criado
        }
     */
    @Test
    void testCreateUserWithException() {
        boolean result = controller.createUser(
                "weak", "invalid", "New", "User",
                "123456789", Arrays.asList(Role.ADMIN));

        assertFalse(result);
        assertEquals(0, mockRepository.findAll().size());
    }

    @Test
    void testGetUserById() {
        User user1 = createTestUser("test1@shodrone.com", "Test", "User", "+1", "123456789", Role.DRONE_TECH);
        user1.setId(1L);
        User user2 = createTestUser("test2@shodrone.com", "Test", "User", "+1", "987654321", Role.ADMIN);
        user2.setId(2L);
        mockRepository.addUsers(Arrays.asList(user1, user2));

        User result = controller.getUserById(2L);

        assertNotNull(result);
        assertEquals("test2@shodrone.com", result.getEmail().getEmail());

        assertNull(controller.getUserById(99L));
    }

    @Test
    void testEnableUser() {
        User user = createTestUser("test@shodrone.com", "Test", "User", "+1", "123456789", Role.DRONE_TECH);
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
        User admin1 = createTestUser("admin1@shodrone.com", "Admin", "User", "+1", "123456789", Role.ADMIN);
        admin1.setId(1L);
        User admin2 = createTestUser("admin2@shodrone.com", "Admin", "User", "+1", "987654321", Role.ADMIN);
        admin2.setId(2L);
        mockRepository.addUsers(Arrays.asList(admin1, admin2));

        boolean result = controller.disableUser(1L);

        assertTrue(result);
        assertFalse(admin1.isActive());
        assertTrue(mockRepository.wasUpdateCalled());
    }

    @Test
    void testDisableLastAdmin() {
        User admin = createTestUser("admin@shodrone.com", "Admin", "User", "+1", "123456789", Role.ADMIN);
        admin.setId(1L);
        mockRepository.addUsers(Arrays.asList(admin));

        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            controller.disableUser(1L);
        });

        assertEquals("Cannot disable the last active administrator", exception.getMessage());

        assertTrue(admin.isActive());
    }

    @Test
    void testDisableNonExistentUser() {
        boolean result = controller.disableUser(99L);

        assertFalse(result);
    }

    @Test
    void testFilterByStatusActive() {
        User activeUser = createTestUser("active@shodrone.com", "Active", "User", "+1", "123456789", Role.SHOW_DESIGNER);
        User inactiveUser = createTestUser("inactive@shodrone.com", "Inactive", "User", "+1", "987654321", Role.SHOW_DESIGNER);
        inactiveUser.disable();
        mockRepository.addUsers(Arrays.asList(activeUser, inactiveUser));

        List<UserDTO> activeUsers = controller.filterByStatus(true);

        // Verificar resultados
        assertEquals(1, activeUsers.size());
        assertEquals("active@shodrone.com", activeUsers.get(0).email.getEmail());
        assertTrue(activeUsers.get(0).isActive);
    }

    @Test
    void testFilterByStatusInactive() {
        User activeUser = createTestUser("active@shodrone.com", "Active", "User", "+1", "123456789", Role.SHOW_DESIGNER);
        User inactiveUser = createTestUser("inactive@shodrone.com", "Inactive", "User", "+1", "987654321", Role.SHOW_DESIGNER);
        inactiveUser.disable();
        mockRepository.addUsers(Arrays.asList(activeUser, inactiveUser));

        List<UserDTO> inactiveUsers = controller.filterByStatus(false);

        assertEquals(1, inactiveUsers.size());
        assertEquals("inactive@shodrone.com", inactiveUsers.get(0).email.getEmail());
        assertFalse(inactiveUsers.get(0).isActive);
    }

    @Test
    void testFilterByName() {
        User user1 = createTestUser("john@shodrone.com", "John", "Doe", "+1", "123456789", Role.SHOW_DESIGNER);
        User user2 = createTestUser("jane@shodrone.com", "Jane", "Smith", "+1", "987654321", Role.SHOW_DESIGNER);
        User user3 = createTestUser("bob@shodrone.com", "Bob", "Johnson", "+1", "555555555", Role.SHOW_DESIGNER);
        mockRepository.addUsers(Arrays.asList(user1, user2, user3));

        List<UserDTO> result = controller.filterByName("jo");

        assertEquals(2, result.size());
        List<String> names = result.stream()
                .map(dto -> dto.name.getFullName())
                .toList();
        assertTrue(names.contains("John Doe"));
        assertTrue(names.contains("Bob Johnson"));
    }

    @Test
    void testFilterByEmail() {
        User user1 = createTestUser("john@shodrone.com", "John", "Doe", "+1", "123456789", Role.CUSTOMER);
        User user2 = createTestUser("jane@shodrone.com", "Jane", "Smith", "+1", "987654321", Role.CUSTOMER);
        User user3 = createTestUser("bob@shodrone.com", "Bob", "Johnson", "+1", "555555555", Role.CUSTOMER);
        mockRepository.addUsers(Arrays.asList(user1, user2, user3));

        List<UserDTO> result = controller.filterByEmail("shodrone");

        assertEquals(3, result.size());
        List<String> emails = result.stream()
                .map(dto -> dto.email.getEmail())
                .toList();
        assertTrue(emails.contains("john@shodrone.com"));
        assertTrue(emails.contains("bob@shodrone.com"));
        assertTrue(emails.contains("jane@shodrone.com"));
    }

    @Test
    void testFilterByRole() {
        User user1 = createTestUser("user@shodrone.com", "Regular", "User", "+1", "123456789", Role.DRONE_TECH);
        User user2 = createTestUser("admin@shodrone.com", "Admin", "User", "+1", "987654321", Role.ADMIN);
        User user3 = createTestUser("both@shodrone.com", "Both", "Roles", "+1", "555555555", Role.DRONE_TECH);
        user3.addRole(Role.ADMIN);
        mockRepository.addUsers(Arrays.asList(user1, user2, user3));

        List<UserDTO> admins = controller.filterByRole(Role.ADMIN);

        assertEquals(2, admins.size());
        List<String> adminEmails = admins.stream()
                .map(dto -> dto.email.getEmail())
                .toList();
        assertTrue(adminEmails.contains("admin@shodrone.com"));
        assertTrue(adminEmails.contains("both@shodrone.com"));

        List<UserDTO> users = controller.filterByRole(Role.DRONE_TECH);

        assertEquals(2, users.size());
        List<String> userEmails = users.stream()
                .map(dto -> dto.email.getEmail())
                .toList();
        assertTrue(userEmails.contains("user@shodrone.com"));
        assertTrue(userEmails.contains("both@shodrone.com"));
    }

    private User createTestUser(String email, String firstName, String lastName, String countryCode, String phone, Role... roles) {
        User user = new User(
                new Email(email, true),
                new Password("Password123!"),
                new Name(firstName, lastName),
                new PhoneNumber(countryCode, phone)
        );
        for (Role role : roles) {
            user.addRole(role);
        }
        return user;
    }

    private static class MockUserRepository extends UserRepository {
        private final List<User> users = new ArrayList<>();
        private boolean updateCalled = false;

        public void addUsers(List<User> usersToAdd) {
            this.users.addAll(usersToAdd);
        }

        @Override
        public List<User> findAll() {
            return new ArrayList<>(users);
        }

        @Override
        public void save(User user) {
            if (user.getId() == null) {
                user.setId((long) (users.size() + 1));
            }
            users.add(user);
        }

        @Override
        public boolean exists(Email email) {
            return users.stream()
                    .anyMatch(u -> u.getEmail().equals(email));
        }

        @Override
        public User update(User user) {
            updateCalled = true;
            for (int i = 0; i < users.size(); i++) {
                if (users.get(i).getId().equals(user.getId())) {
                    users.set(i, user);
                    break;
                }
            }
            return user;
        }

        public boolean wasUpdateCalled() {
            return updateCalled;
        }
    }
}