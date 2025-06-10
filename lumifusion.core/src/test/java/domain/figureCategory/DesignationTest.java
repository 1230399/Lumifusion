package domain.figureCategory;

import domain.valueObjects.Designation;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DesignationTest {

    @Test
    void testValidDesignationCreation() {
        Designation d = new Designation("Valid Designation");
        assertEquals("Valid Designation", d.getDesignation());
    }

    @Test
    void testDesignationWithAccentsIsValid() {
        Designation d = new Designation("José Álvaro");
        assertEquals("José Álvaro", d.getDesignation());
    }

    @Test
    void testDesignationMaxLengthAllowed() {
        String fiftyCharString = "A".repeat(50);
        Designation d = new Designation(fiftyCharString);
        assertEquals(fiftyCharString, d.getDesignation());
    }

    @Test
    void testDesignationExceedingMaxLengthThrowsException() {
        String tooLong = "A".repeat(51);
        Exception exception = assertThrows(IllegalArgumentException.class, () -> new Designation(tooLong));
        assertTrue(exception.getMessage().contains("cannot exceed 50 characters"));
    }

    @Test
    void testDesignationWithInvalidCharactersThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> new Designation("Invalid123"));
        assertThrows(IllegalArgumentException.class, () -> new Designation("Name!@#"));
    }

    @Test
    void testEmptyDesignationThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> new Designation(""));
    }

    @Test
    void testBlankDesignationThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> new Designation("   "));
    }

    @Test
    void testNullDesignationThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> new Designation(null));
    }

    @Test
    void testEqualsAndHashCode() {
        Designation d1 = new Designation("Manager");
        Designation d2 = new Designation("Manager");
        Designation d3 = new Designation("Engineer");

        assertEquals(d1, d2);
        assertNotEquals(d1, d3);
        assertEquals(d1.hashCode(), d2.hashCode());
    }

    @Test
    void testToStringReturnsDesignation() {
        Designation d = new Designation("Supervisor");
        assertEquals("Supervisor", d.toString());
    }

    @Test
    void testDesignationWithSpacesAndApostrophes() {
        Designation d = new Designation("Jean-Luc d'Arcy");
        assertEquals("Jean-Luc d'Arcy", d.getDesignation());
    }
}
