package domain.valueObjects;

import domain.users.Password;
import org.junit.Test;

import static org.junit.Assert.*;

public class PasswordTest {

    @Test
    public void ensure_valid_password_is_hashed() {
        Password password = new Password("Abcdef1!");
        assertTrue(password.checkPassword("Abcdef1!"));
    }

    @Test
    public void ensure_invalid_password_format_throws_exception() {
        assertThrows(IllegalArgumentException.class, () -> new Password("short"));
        assertThrows(IllegalArgumentException.class, () -> new Password("lowercase1!"));
        assertThrows(IllegalArgumentException.class, () -> new Password("UPPERCASE1!"));
        assertThrows(IllegalArgumentException.class, () -> new Password("NoNumber!"));
        assertThrows(IllegalArgumentException.class, () -> new Password("NoSpecial1"));
    }

    @Test
    public void ensure_check_password_returns_false_on_wrong_password() {
        Password password = new Password("Abcdef1!");
        assertFalse(password.checkPassword("Wrong1!"));
    }

    // Password with null value should be rejected by isValid() and constructor
    @Test
    public void test_null_password_is_rejected() {
        // Arrange & Act
        boolean isValid = Password.isValid(null);

        // Assert
        assertFalse(isValid);

        // Test constructor throws exception with null password
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            new Password(null);
        });

        assertEquals("Invalid password format", exception.getMessage());
    }

    // Returns a hash code based on object identity using System.identityHashCode
    @Test
    public void test_hash_code_uses_identity_hash_code() {
        Password password = new Password("!Secret123");

        int expectedHashCode = System.identityHashCode(password);
        int actualHashCode = password.hashCode();

        assertEquals(expectedHashCode, actualHashCode);
    }

    // Different Password objects with identical content return different hash codes
    @Test
    public void test_identical_passwords_have_different_hash_codes() {
        Password password1 = new Password("secret123A!");
        Password password2 = new Password("secret123A!");
        Password password3 = new Password();


        assertNotEquals(password1.hashCode(), password2.hashCode());
        assertNotEquals(password3.hashCode(), password1.hashCode());
    }
}