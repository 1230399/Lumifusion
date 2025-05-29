package domain.valueObjects;

import org.junit.Test;

import static org.junit.Assert.*;

public class PhoneNumberTest {


    // Creating a PhoneNumber with valid country code and number
    @Test
    public void test_create_phone_number_with_valid_inputs() {
        // Arrange
        String countryCode = "+44";
        String number = "123456789";

        // Act
        PhoneNumber phoneNumber = new PhoneNumber(countryCode, number);
        PhoneNumber phoneNumber2 = new PhoneNumber();

        // Assert
        assertNull(phoneNumber2.getCountryCode());
        assertEquals(countryCode, phoneNumber.getCountryCode());
        assertEquals(number, phoneNumber.getNumber());
        assertEquals("+44 123456789", phoneNumber.toString());
    }

    // Creating a PhoneNumber with default country code (+351)
    @Test
    public void test_create_phone_number_with_default_country_code() {
        // Arrange
        String number = "987654321";

        // Act
        PhoneNumber phoneNumber = new PhoneNumber(number);

        // Assert
        assertEquals("+351", phoneNumber.getCountryCode());
        assertEquals(number, phoneNumber.getNumber());
        assertEquals("+351 987654321", phoneNumber.toString());
    }

    // Creating a PhoneNumber with null country code
    @Test
    public void test_create_phone_number_with_null_country_code() {
        // Arrange
        String countryCode = null;
        String number = "123456789";

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new PhoneNumber(countryCode, number)
        );

        assertEquals("Country code cannot be null or empty.", exception.getMessage());
    }

    // Creating a PhoneNumber with empty country code
    @Test
    public void test_create_phone_number_with_empty_country_code() {
        // Arrange
        String countryCode = "";
        String number = "123456789";

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new PhoneNumber(countryCode, number)
        );

        assertEquals("Country code cannot be null or empty.", exception.getMessage());
    }

    // Creating a PhoneNumber with country code not starting with '+'
    @Test
    public void test_create_phone_number_with_invalid_country_code_format() {
        // Arrange
        String countryCode = "44";
        String number = "123456789";

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new PhoneNumber(countryCode, number)
        );

        assertEquals("Invalid country code format. Should be like +XXX.", exception.getMessage());
    }

    // Same object reference returns true
    @Test
    public void test_same_object_reference_returns_true() {
        PhoneNumber phoneNumber = new PhoneNumber("+1", "555-123-4567");

        boolean result = phoneNumber.equals(phoneNumber);

        assertTrue(result);
    }

    // Two PhoneNumber objects with identical country codes and numbers are equal
    @Test
    public void test_identical_phone_numbers_are_equal() {
        PhoneNumber phoneNumber1 = new PhoneNumber("+1", "555-123-4567");
        PhoneNumber phoneNumber2 = new PhoneNumber("+1", "555-123-4567");

        boolean result = phoneNumber1.equals(phoneNumber2);

        assertTrue(result);
    }

    // Comparing with null returns false
    @Test
    public void test_comparing_with_null_returns_false() {
        PhoneNumber phoneNumber = new PhoneNumber("+1", "555-123-4567");

        boolean result = phoneNumber.equals(null);

        assertFalse(result);
    }

    // Comparing with different object type returns false
    @Test
    public void test_comparing_with_different_object_type_returns_false() {
        PhoneNumber phoneNumber = new PhoneNumber("+1", "555-123-4567");
        String differentObject = "Not a PhoneNumber";

        boolean result = phoneNumber.equals(differentObject);

        assertFalse(result);
    }

    // PhoneNumbers with different formatting but same digits are equal
    @Test
    public void test_phone_numbers_with_different_formatting_but_same_digits_are_equal() {
        PhoneNumber phoneNumber1 = new PhoneNumber("+1", "555-123-4567");
        PhoneNumber phoneNumber2 = new PhoneNumber("+1", "(555) 123 4567");

        boolean result = phoneNumber1.equals(phoneNumber2);

        assertTrue(result);
    }

    @Test
    public void test_consistent_hash_code_for_same_phone_number() {
        PhoneNumber phoneNumber = new PhoneNumber("+1", "555-1234");
        int firstHashCode = phoneNumber.hashCode();
        int secondHashCode = phoneNumber.hashCode();

        assertEquals(firstHashCode, secondHashCode);
    }

    // Normalizes phone number by removing non-digit characters from country code and number
    @Test
    public void test_normalizes_phone_number_by_removing_non_digits() {
        PhoneNumber phoneNumber1 = new PhoneNumber("+1", "555-1234");
        PhoneNumber phoneNumber2 = new PhoneNumber("+1", "5551234");

        assertEquals(phoneNumber1.hashCode(), phoneNumber2.hashCode());
    }


    // Handles phone numbers with spaces, hyphens, and parentheses
    @Test
    public void test_handles_phone_numbers_with_formatting_characters() {
        PhoneNumber phoneNumber1 = new PhoneNumber("+1", "555-123-4567");
        PhoneNumber phoneNumber2 = new PhoneNumber("+1", "(555) 123 4567");
        PhoneNumber phoneNumber3 = new PhoneNumber("+1", "5551234567");

        assertEquals(phoneNumber1.hashCode(), phoneNumber2.hashCode());
        assertEquals(phoneNumber2.hashCode(), phoneNumber3.hashCode());
    }

    // Maintains hash code contract with equals() method
    @Test
    public void test_hash_code_contract_with_equals_method() {
        PhoneNumber phoneNumber1 = new PhoneNumber("+1", "555-123-4567");
        PhoneNumber phoneNumber2 = new PhoneNumber("+1", "(555) 123 4567");

        // If two objects are equal according to equals(), their hash codes must be equal
        assertTrue(phoneNumber1.equals(phoneNumber2));
        assertEquals(phoneNumber1.hashCode(), phoneNumber2.hashCode());

        // Different phone numbers should have different hash codes (not guaranteed but likely)
        PhoneNumber phoneNumber3 = new PhoneNumber("+1", "555-999-8888");
        assertFalse(phoneNumber1.equals(phoneNumber3));
        // Note: Different objects can have the same hash code, but it's unlikely for different phone numbers
    }

    // Country Code Validation Tests

    @Test
    public void ensureCountryCodeCannotBeNull() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new PhoneNumber(null, "123456789")
        );
        assertEquals("Country code cannot be null or empty.", exception.getMessage());
    }

    @Test
    public void ensureCountryCodeCannotBeEmpty() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new PhoneNumber("", "123456789")
        );
        assertEquals("Country code cannot be null or empty.", exception.getMessage());
    }

    @Test
    public void ensureCountryCodeCannotBeBlank() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new PhoneNumber("   ", "123456789")
        );
        assertEquals("Country code cannot be null or empty.", exception.getMessage());
    }

    @Test
    public void ensureCountryCodeMustStartWithPlus() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new PhoneNumber("351", "123456789")
        );
        assertEquals("Invalid country code format. Should be like +XXX.", exception.getMessage());
    }

    @Test
    public void ensureCountryCodeMustContainOnlyDigitsAfterPlus() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new PhoneNumber("+35A", "123456789")
        );
        assertEquals("Invalid country code format. Should be like +XXX.", exception.getMessage());
    }


    @Test
    public void ensureCountryCodeCannotBeTooLong() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new PhoneNumber("+12345", "123456789")
        );
        assertEquals("Country code should be between 2 and 5 characters.", exception.getMessage());
    }

    // Phone Number Validation Tests

    @Test
    public void ensurePhoneNumberCannotBeNull() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new PhoneNumber("+351", null)
        );
        assertEquals("Phone number cannot be null or empty.", exception.getMessage());
    }

    @Test
    public void ensurePhoneNumberCannotBeEmpty() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new PhoneNumber("+351", "")
        );
        assertEquals("Phone number cannot be null or empty.", exception.getMessage());
    }

    @Test
    public void ensurePhoneNumberCannotBeBlank() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new PhoneNumber("+351", "   ")
        );
        assertEquals("Phone number cannot be null or empty.", exception.getMessage());
    }


    @Test
    public void ensurePhoneNumberCannotBeTooShort() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new PhoneNumber("+351", "12345")
        );
        assertEquals("Phone number should have between 6 and 15 digits.", exception.getMessage());
    }

    @Test
    public void ensurePhoneNumberCannotBeTooLong() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new PhoneNumber("+351", "1234567890123456")
        );
        assertEquals("Phone number should have between 6 and 15 digits.", exception.getMessage());
    }

    // Valid Phone Number Tests

    @Test
    public void ensureValidPhoneNumberIsAccepted() {
        PhoneNumber phoneNumber = new PhoneNumber("+351", "123456789");
        assertEquals("+351", phoneNumber.getCountryCode());
        assertEquals("123456789", phoneNumber.getNumber());
    }

    @Test
    public void ensurePhoneNumberWithFormattingIsAccepted() {
        PhoneNumber phoneNumber = new PhoneNumber("+351", "123-456-789");
        assertEquals("+351", phoneNumber.getCountryCode());
        assertEquals("123-456-789", phoneNumber.getNumber());
    }

    @Test
    public void ensureDefaultConstructorUsesPortugalCountryCode() {
        PhoneNumber phoneNumber = new PhoneNumber("123456789");
        assertEquals("+351", phoneNumber.getCountryCode());
        assertEquals("123456789", phoneNumber.getNumber());
    }

    @Test
    public void ensureBoundaryCountryCodeLengthIsAccepted() {
        // Minimum valid length (2 characters: + and 1 digit)
        PhoneNumber phoneNumber1 = new PhoneNumber("+1", "123456789");
        assertEquals("+1", phoneNumber1.getCountryCode());

        // Maximum valid length (5 characters: + and 4 digits)
        PhoneNumber phoneNumber2 = new PhoneNumber("+1234", "123456789");
        assertEquals("+1234", phoneNumber2.getCountryCode());
    }

    @Test
    public void ensureBoundaryPhoneNumberLengthIsAccepted() {
        // Minimum valid length (6 digits)
        PhoneNumber phoneNumber1 = new PhoneNumber("+351", "123456");
        assertEquals("123456", phoneNumber1.getNumber());

        // Maximum valid length (15 digits)
        PhoneNumber phoneNumber2 = new PhoneNumber("+351", "123456789012345");
        assertEquals("123456789012345", phoneNumber2.getNumber());
    }

    @Test
    public void test_default_constructor_with_invalid_number() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new PhoneNumber("12345")
        );
        assertEquals("Phone number should have between 6 and 15 digits.", exception.getMessage());
    }

    @Test
    public void test_default_constructor_with_special_characters() {
        PhoneNumber phoneNumber = new PhoneNumber("(123) 456-7890");
        assertEquals("+351", phoneNumber.getCountryCode());
        assertEquals("(123) 456-7890", phoneNumber.getNumber());
    }

    @Test
    public void test_default_constructor_with_whitespace_number() {
        PhoneNumber phoneNumber = new PhoneNumber("123 456 789");
        assertEquals("+351", phoneNumber.getCountryCode());
        assertEquals("123 456 789", phoneNumber.getNumber());
    }

    @Test
    public void test_default_constructor_with_maximum_length() {
        PhoneNumber phoneNumber = new PhoneNumber("123456789012345");
        assertEquals("+351", phoneNumber.getCountryCode());
        assertEquals("123456789012345", phoneNumber.getNumber());
    }

    @Test
    public void ensurePhoneNumberWithSpecialCharactersIsRejected() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new PhoneNumber("+351", "123#456@789")
        );
        assertEquals("Phone number should contain only digits, spaces, hyphens or parentheses.", exception.getMessage());
    }

    @Test
    public void ensurePhoneNumberWithLettersIsRejected() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new PhoneNumber("+351", "123ABC4567")
        );
        assertEquals("Phone number should contain only digits, spaces, hyphens or parentheses.", exception.getMessage());
    }

    @Test
    public void ensurePhoneNumberWithMultipleSpacesIsAccepted() {
        PhoneNumber phoneNumber = new PhoneNumber("+351", "123  456   789");
        assertEquals("123  456   789", phoneNumber.getNumber());
    }

    @Test
    public void ensurePhoneNumberWithComplexFormattingIsAccepted() {
        PhoneNumber phoneNumber = new PhoneNumber("+351", "(123) 456-789");
        assertEquals("(123) 456-789", phoneNumber.getNumber());
    }

    @Test
    public void ensurePhoneNumberWithOnlyParenthesesIsAccepted() {
        PhoneNumber phoneNumber = new PhoneNumber("+351", "(123456789)");
        assertEquals("(123456789)", phoneNumber.getNumber());
    }


    @Test
    public void ensurePhoneNumberWithOnlySpacesIsRejected() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new PhoneNumber("+351", "          ")
        );
        assertEquals("Phone number cannot be null or empty.", exception.getMessage());
    }

}
