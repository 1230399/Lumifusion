package domain.users;

import domain.valueObjects.Email;
import domain.valueObjects.Name;
import domain.valueObjects.Password;
import domain.valueObjects.PhoneNumber;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    private User user;
    private Email email;
    private Password password;
    private Name name;
    private PhoneNumber phoneNumber;

    @BeforeEach
    void setUp() {
        email = new Email("test@shodrone.com", true);
        password = new Password("Password123!"); // Assuming Password constructor validates rules
        name = new Name("John", "Doe");
        phoneNumber = new PhoneNumber("+351", "123456789");
        user = new User(email, password, name, phoneNumber);
    }

    @Test
    void testEmptyConstructor() {
        User emptyUser = new User();
        assertNull(emptyUser.getEmail());
        assertNull(emptyUser.getPassword());
        assertNull(emptyUser.getName());
        assertNull(emptyUser.getPhoneNumber());
        assertTrue(emptyUser.isEnabled());
        assertNotNull(emptyUser.getRoles());
        assertTrue(emptyUser.getRoles().isEmpty());
    }

    @Test
    void testParameterizedConstructor() {
        assertEquals(email, user.getEmail());
        assertEquals(password, user.getPassword());
        assertEquals(name, user.getName());
        assertEquals(phoneNumber, user.getPhoneNumber());
        assertTrue(user.isEnabled());
        assertNotNull(user.getRoles());
        assertTrue(user.getRoles().isEmpty());
    }

    @Test
    void testSetGetId() {
        assertNull(user.getId());
        Long id = 1L;
        user.setId(id);
        assertEquals(id, user.getId());
    }

    @Test
    void testSetGetEmail() {
        Email newEmail = new Email("new@shodrone.com", true);
        user.setEmail(newEmail);
        assertEquals(newEmail, user.getEmail());
    }

    @Test
    void testSetGetPassword() {
        Password newPassword = new Password("NewPassword123!");
        user.setPassword(newPassword);
        assertEquals(newPassword, user.getPassword());
    }

    @Test
    void testSetGetName() {
        Name newName = new Name("Jane", "Smith");
        user.setName(newName);
        assertEquals(newName, user.getName());
    }

    @Test
    void testSetGetPhoneNumber() {
        PhoneNumber newPhoneNumber = new PhoneNumber("+44", "987654321");
        user.setPhoneNumber(newPhoneNumber);
        assertEquals(newPhoneNumber, user.getPhoneNumber());
    }

    @Test
    void testSetGetRoles() {
        Set<Role> roles = new HashSet<>();
        roles.add(Role.ADMIN);
        roles.add(Role.CUSTOMER);
        user.setRoles(roles);
        assertEquals(roles, user.getRoles());
    }

    @Test
    void testSetGetEnabled() {
        assertTrue(user.isEnabled());
        user.setEnabled(false);
        assertFalse(user.isEnabled());
    }

    @Test
    void testAddRole() {
        assertTrue(user.getRoles().isEmpty());
        user.addRole(Role.ADMIN);
        assertEquals(1, user.getRoles().size());
        assertTrue(user.getRoles().contains(Role.ADMIN));
    }

    @Test
    void testRemoveRole() {
        user.addRole(Role.ADMIN);
        user.addRole(Role.CUSTOMER);
        assertEquals(2, user.getRoles().size());

        user.removeRole(Role.ADMIN);
        assertEquals(1, user.getRoles().size());
        assertFalse(user.getRoles().contains(Role.ADMIN));
        assertTrue(user.getRoles().contains(Role.CUSTOMER));
    }

    @Test
    void testHasRole() {
        assertFalse(user.hasRole(Role.ADMIN));

        user.addRole(Role.ADMIN);
        assertTrue(user.hasRole(Role.ADMIN));
        assertFalse(user.hasRole(Role.CRM_MANAGER));
    }

    @Test
    void testEnableDisable() {
        // Default is enabled
        assertTrue(user.isEnabled());
        assertTrue(user.isActive());

        user.disable();
        assertFalse(user.isEnabled());
        assertFalse(user.isActive());

        user.enable();
        assertTrue(user.isEnabled());
        assertTrue(user.isActive());
    }

    @Test
    void testEquals() {
        // Same email should be equal
        User sameEmailUser = new User(
                new Email("test@shodrone.com", true),
                new Password("OtherPassword123!"),
                new Name("Other", "Person"),
                new PhoneNumber("+1", "5551234567")
        );
        assertEquals(user, sameEmailUser);

        // Different email should not be equal
        User differentEmailUser = new User(
                new Email("different@shodrone.com", true),
                password,
                name,
                phoneNumber
        );
        assertNotEquals(user, differentEmailUser);

        // Non-user object should not be equal
        assertNotEquals(user, "Not a user");

        // Null should not be equal
        assertNotEquals(user, null);

        // Same object should be equal to itself
        assertEquals(user, user);
    }

    @Test
    void testHashCode() {
        // Same email should produce same hashcode
        User sameEmailUser = new User(
                new Email("test@shodrone.com", true),
                new Password("OtherPassword123!"),
                new Name("Other", "Person"),
                new PhoneNumber("+1", "5551234567")
        );
        assertEquals(user.hashCode(), sameEmailUser.hashCode());

        // Different email should produce different hashcode
        User differentEmailUser = new User(
                new Email("different@shodrone.com", true),
                password,
                name,
                phoneNumber
        );
        assertNotEquals(user.hashCode(), differentEmailUser.hashCode());
    }
}