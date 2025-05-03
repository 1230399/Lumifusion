package domain.valueObjects;

import org.junit.Test;
import static org.junit.Assert.*;

public class PasswordTest {


    // Valid password with all requirements should create a Password object with hashed value
    @Test
    public void test_valid_password_creates_object_with_hashed_value() {
        // Arrange
        String validPassword = "Password1!";

        // Act
        Password password = new Password(validPassword);

        // Assert
        assertNotNull(password);
        assertNotNull(password.checkPassword(validPassword));
        assertTrue(password.checkPassword(validPassword));
    }

    // checkPassword() should return true when given the correct plain password
    @Test
    public void test_check_password_returns_true_for_correct_password() {
        // Arrange
        String plainPassword = "StrongP@ss123";
        Password password = new Password(plainPassword);

        // Act
        boolean result = password.checkPassword(plainPassword);

        // Assert
        assertTrue(result);

        // Also verify it returns false for incorrect password
        assertFalse(password.checkPassword("WrongP@ss123"));
    }

    // Password with minimum length (8 chars) but meeting all other requirements should be valid
    @Test
    public void test_minimum_length_password_is_valid() {
        // Arrange
        String minLengthPassword = "Aa1!wxyz"; // Exactly 8 chars with all requirements

        // Act
        boolean isValid = Password.isValid(minLengthPassword);

        // Assert
        assertTrue(isValid);

        // Also verify we can create a Password object with it
        Password password = new Password(minLengthPassword);
        assertNotNull(password);
        assertTrue(password.checkPassword(minLengthPassword));
    }

    // Password with exactly one uppercase, one lowercase, one number, one special char should be valid
    @Test
    public void test_password_with_minimum_requirements_is_valid() {
        // Arrange
        String minRequirementsPassword = "Abcdefg1!"; // One uppercase, one lowercase, one number, one special

        // Act
        boolean isValid = Password.isValid(minRequirementsPassword);

        // Assert
        assertTrue(isValid);

        // Test a few variations to ensure all requirements are checked
        assertFalse(Password.isValid("abcdefg1!")); // No uppercase
        assertFalse(Password.isValid("ABCDEFG1!")); // No lowercase
        assertFalse(Password.isValid("Abcdefgh!")); // No number
        assertFalse(Password.isValid("Abcdefg12")); // No special char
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