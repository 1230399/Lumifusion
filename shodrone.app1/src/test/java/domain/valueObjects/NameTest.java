package domain.valueObjects;

import org.junit.Test;

import static org.junit.Assert.*;

public class NameTest {


    // Creating a Name object with valid first and last names
    @Test
    public void test_create_name_with_valid_names() {
        // Arrange
        String firstName = "John";
        String lastName = "Doe";

        // Act
        Name name = new Name(firstName, lastName);
        Name name2 = new Name();

        // Assert
        assertNull(name2.getFirstName());
        assertNull(name2.getLastName());
        assertEquals(firstName, name.getFirstName());
        assertEquals(lastName, name.getLastName());
    }

    // Getting first name and last name from a valid Name object
    @Test
    public void test_get_first_and_last_name() {
        // Arrange
        String firstName = "Jane";
        String lastName = "Smith";
        Name name = new Name(firstName, lastName);

        // Act
        String retrievedFirstName = name.getFirstName();
        String retrievedLastName = name.getLastName();

        // Assert
        assertEquals(firstName, retrievedFirstName);
        assertEquals(lastName, retrievedLastName);
        assertEquals(firstName + " " + lastName, name.getFullName());
        assertEquals(firstName + " " + lastName, name.toString());
    }

    // Creating Name with null first name (should throw IllegalArgumentException)
    @Test
    public void test_create_name_with_null_first_name() {
        // Arrange
        String firstName = null;
        String lastName = "Doe";

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Name(firstName, lastName)
        );

        assertEquals("First name cannot be null or empty.", exception.getMessage());
    }

    // Creating Name with null last name (should throw IllegalArgumentException)
    @Test
    public void test_create_name_with_null_last_name() {
        // Arrange
        String firstName = "John";
        String lastName = null;

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Name(firstName, lastName)
        );

        assertEquals("Last name cannot be null or empty.", exception.getMessage());
    }

    // Creating Name with empty or blank first name (should throw IllegalArgumentException)
    @Test
    public void test_create_name_with_empty_first_name() {
        // Arrange
        String firstName = "   ";
        String lastName = "Doe";

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Name(firstName, lastName)
        );

        assertEquals("First name cannot be null or empty.", exception.getMessage());
    }

    @Test
    public void test_equals_same_object() {
        Name name = new Name("John", "Doe");
        assertTrue(name.equals(name));
    }

    @Test
    public void test_equals_different_objects_same_values() {
        Name name1 = new Name("John", "Doe");
        Name name2 = new Name("John", "Doe");
        assertTrue(name1.equals(name2));
    }


    @Test
    public void test_hashCode_same_values() {
        Name name1 = new Name("John", "Doe");
        Name name2 = new Name("John", "Doe");
        assertEquals(name1.hashCode(), name2.hashCode());
    }

    @Test
    public void test_hashCode_different_values() {
        Name name1 = new Name("John", "Doe");
        Name name2 = new Name("Jane", "Smith");
        assertNotEquals(name1.hashCode(), name2.hashCode());
    }


    @Test
    public void test_create_name_with_invalid_characters() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Name("John123", "Doe")
        );
        assertEquals("First name contains invalid characters.", exception.getMessage());

        exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Name("John", "Doe!")
        );
        assertEquals("Last name contains invalid characters.", exception.getMessage());
    }

    @Test
    public void test_create_name_with_too_short_names() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Name("J", "Doe")
        );
        assertEquals("First name must be at least 2 characters.", exception.getMessage());

        exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Name("John", "D")
        );
        assertEquals("Last name must be at least 2 characters.", exception.getMessage());
    }

    @Test
    public void test_create_name_with_too_long_names() {
        String longName = "A".repeat(51);
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Name(longName, "Doe")
        );
        assertEquals("First name cannot exceed 50 characters.", exception.getMessage());

        exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Name("John", longName)
        );
        assertEquals("Last name cannot exceed 50 characters.", exception.getMessage());
    }

    @Test
    public void test_create_name_with_boundary_length() {
        String validName = "A".repeat(50);
        Name name = new Name(validName, validName);
        assertEquals(validName, name.getFirstName());
        assertEquals(validName, name.getLastName());
    }

    @Test
    public void test_create_name_with_special_characters() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Name("John@", "Doe")
        );
        assertEquals("First name contains invalid characters.", exception.getMessage());

        exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Name("John", "Doe#")
        );
        assertEquals("Last name contains invalid characters.", exception.getMessage());
    }
}