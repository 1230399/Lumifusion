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
private final Email email = new Email("john@shodrone.com");
    private final Password password = new Password("Abcdef1!");
    private final Name name = new Name("John", "Doe");
    private final PhoneNumber phone = new PhoneNumber("+351", "912345678");

    @Test
    void ensure_user_is_created_with_all_fields() {
        User user = new User(email, password, name, phone);
        assertEquals(email, user.getEmail());
        assertEquals(name, user.getName());
        assertEquals(phone, user.getPhoneNumber());
        assertTrue(user.isEnabled());
    }

    @Test
    void ensure_user_creation_fails_with_null_fields() {
        assertThrows(IllegalArgumentException.class, () -> new User(null, password, name, phone));
        assertThrows(IllegalArgumentException.class, () -> new User(email, null, name, phone));
        assertThrows(IllegalArgumentException.class, () -> new User(email, password, null, phone));
        assertThrows(IllegalArgumentException.class, () -> new User(email, password, name, null));
    }

    @Test
    void ensure_add_role_adds_role_to_user() {
        User user = new User(email, password, name, phone);
        user.addRole(Role.ADMIN);
        assertTrue(user.hasRole(Role.ADMIN));
    }

    @Test
    void ensure_remove_role_removes_role_from_user() {
        User user = new User(email, password, name, phone);
        user.addRole(Role.ADMIN);
        user.removeRole(Role.ADMIN);
        assertFalse(user.hasRole(Role.ADMIN));
    }

    @Test
    void ensure_enable_sets_user_to_enabled() {
        User user = new User(email, password, name, phone);
        user.disable();
        user.enable();
        assertTrue(user.isActive());
    }

    @Test
    void ensure_disable_sets_user_to_disabled() {
        User user = new User(email, password, name, phone);
        user.disable();
        assertFalse(user.isActive());
    }

    @Test
    void ensure_change_email_sets_new_email() {
        User user = new User(email, password, name, phone);
        Email newEmail = new Email("new@shodrone.com");
        user.changeEmail(newEmail);
        assertEquals(newEmail, user.getEmail());
    }

    @Test
    void ensure_change_phone_sets_new_phone_number() {
        User user = new User(email, password, name, phone);
        PhoneNumber newPhone = new PhoneNumber("+351", "923456789");
        user.changePhoneNumber(newPhone);
        assertEquals(newPhone, user.getPhoneNumber());
    }

    @Test
    void ensure_equals_compares_by_email() {
        User user1 = new User(email, password, name, phone);
        User user2 = new User(email, password, name, phone);
        assertEquals(user1, user2);
    }

    @Test
    void ensure_hash_compares_by_email() {
        User user1 = new User(email, password, name, phone);
        User user2 = new User(email, password, name, phone);
        assertEquals(user1.hashCode(), user2.hashCode());
    }

    @Test
    void ensure_get_password(){
        User user = new User(email, password, name, phone);
        assertEquals(password, user.getPassword());
    }

    @Test
    void ensure_get_roles(){
        User user = new User(email, password, name, phone);
        user.addRole(Role.ADMIN);
        Set<Role> roles = user.getRoles();
        assertTrue(roles.contains(Role.ADMIN));
    }
}