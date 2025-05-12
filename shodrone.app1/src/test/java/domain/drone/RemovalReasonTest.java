package domain.drone;

import org.junit.Test;

import static org.junit.Assert.*;

public class RemovalReasonTest {

    // Default constructor creates a RemovalReason instance with null value
    @Test
    public void test_default_constructor_creates_instance_with_null_value() {
        RemovalReason removalReason = new RemovalReason();

        assertNull(removalReason.getRemovalValue());
    }

    // Default constructor allows JPA/Hibernate to instantiate the entity
    @Test
    public void test_default_constructor_supports_jpa_instantiation() {
        RemovalReason removalReason = new RemovalReason();

        assertNotNull(removalReason);
        assertTrue(removalReason instanceof RemovalReason);
    }

    @Test
    public void ensureRemovalReasonRejectsValueLongerThan255Characters() {
        // Arrange
        String tooLongValue = "a".repeat(256); // Creates a string with 256 'a' characters

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new RemovalReason(tooLongValue)
        );

        assertEquals("Removal reason must be less than 255 characters", exception.getMessage());
    }

    @Test
    public void ensureRemovalReasonAcceptsValidValue() {
        // Arrange
        String validValue = "a".repeat(255); // Creates a string with exactly 255 'a' characters

        // Act
        RemovalReason removalReason = new RemovalReason(validValue);

        // Assert
        assertEquals(validValue, removalReason.getRemovalValue());
    }


    // Creating a RemovalReason with a valid string value
    @Test
    public void test_create_removal_reason_with_valid_value() {
        String validReason = "Damaged beyond repair";
        RemovalReason removalReason = new RemovalReason(validReason);

        assertNotNull(removalReason);
        assertEquals(validReason, removalReason.getRemovalValue());
    }

    // Getting the value from a RemovalReason object
    @Test
    public void test_get_value_from_removal_reason() {
        String expectedValue = "Obsolete model";
        RemovalReason removalReason = new RemovalReason(expectedValue);

        String actualValue = removalReason.getRemovalValue();

        assertEquals(expectedValue, actualValue);
        assertEquals(expectedValue, removalReason.toString());
    }

    // Creating a RemovalReason with null value should throw IllegalArgumentException
    @Test
    public void test_create_removal_reason_with_null_value() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new RemovalReason(null)
        );

        assertEquals("Removal reason cannot be empty", exception.getMessage());
    }

    // Creating a RemovalReason with empty string should throw IllegalArgumentException
    @Test
    public void test_create_removal_reason_with_empty_string() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new RemovalReason("")
        );

        assertEquals("Removal reason cannot be empty", exception.getMessage());
    }

    // Creating a RemovalReason with only whitespace should throw IllegalArgumentException
    @Test
    public void test_create_removal_reason_with_only_whitespace() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new RemovalReason("   ")
        );

        assertEquals("Removal reason cannot be empty", exception.getMessage());
    }

    @Test
    public void test_valid_eight_character_serial_number() {
        String validSerialNumber = "12345ABC";
        SerialNumber serialNumber = new SerialNumber(validSerialNumber);

        assertEquals("12345ABC", serialNumber.getSerialValue());
    }

    // Creating a SerialNumber with a valid 12-character alphanumeric string
    @Test
    public void test_valid_twelve_character_serial_number() {
        String validSerialNumber = "12345ABCDEFG";
        SerialNumber serialNumber = new SerialNumber(validSerialNumber);

        assertEquals("12345ABCDEFG", serialNumber.getSerialValue());
    }

    // Creating a SerialNumber with null value throws IllegalArgumentException
    @Test
    public void test_null_serial_number_throws_exception() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new SerialNumber(null)
        );

        assertEquals("Invalid serial number format. Must be 8-12 alphanumeric characters.", exception.getMessage());
    }

    // Creating a SerialNumber with empty string throws IllegalArgumentException
    @Test
    public void test_empty_serial_number_throws_exception() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new SerialNumber("")
        );

        assertEquals("Invalid serial number format. Must be 8-12 alphanumeric characters.", exception.getMessage());
    }

    // Creating a SerialNumber with invalid characters (non-alphanumeric) throws IllegalArgumentException
    @Test
    public void test_invalid_characters_throws_exception() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new SerialNumber("ABC123!@#")
        );

        assertEquals("Invalid serial number format. Must be 8-12 alphanumeric characters.", exception.getMessage());
    }

    // Returns true when comparing an object with itself
    @Test
    public void test_equals_returns_true_for_same_object() {
        RemovalReason reason = new RemovalReason("Damaged");

        boolean result = reason.equals(reason);

        assertTrue(result);
    }

    // Returns true when comparing two RemovalReason objects with the same value
    @Test
    public void test_equals_returns_true_for_same_value() {
        RemovalReason reason1 = new RemovalReason("Obsolete");
        RemovalReason reason2 = new RemovalReason("Obsolete");

        boolean result = reason1.equals(reason2);

        assertTrue(result);
    }

    // Returns false when comparing with null
    @Test
    public void test_equals_returns_false_for_null() {
        RemovalReason reason = new RemovalReason("Lost");

        boolean result = reason.equals(null);

        assertFalse(result);
    }

    // Returns false when comparing with an object of a different class
    @Test
    public void test_equals_returns_false_for_different_class() {
        RemovalReason reason = new RemovalReason("Stolen");
        String differentObject = "Stolen";

        boolean result = reason.equals(differentObject);

        assertFalse(result);
    }

    // Returns consistent hash code for same value
    @Test
    public void test_consistent_hash_code_for_same_value() {
        RemovalReason reason = new RemovalReason("Damaged");

        int hashCode1 = reason.hashCode();
        int hashCode2 = reason.hashCode();

        assertEquals(hashCode1, hashCode2);
    }

    // Returns same hash code for equal RemovalReason objects
    @Test
    public void test_same_hash_code_for_equal_objects() {
        RemovalReason reason1 = new RemovalReason("Obsolete");
        RemovalReason reason2 = new RemovalReason("Obsolete");

        int hashCode1 = reason1.hashCode();
        int hashCode2 = reason2.hashCode();

        assertEquals(hashCode1, hashCode2);
    }


}



