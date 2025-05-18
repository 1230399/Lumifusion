package domain.valueObjects;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DescriptionTest {

    @Test
    void constructor_nullOrEmpty_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> new Description(null));
        assertThrows(IllegalArgumentException.class,
                () -> new Description("   "));
    }

    @Test
    void constructor_tooLong_throws() {
        String longText = "a".repeat(1001);
        assertThrows(IllegalArgumentException.class,
                () -> new Description(longText));
    }

    @Test
    void equalsAndHashCode() {
        Description d1 = new Description("Test");
        Description d2 = new Description("Test");
        Description d3 = new Description("Other");

        assertEquals(d1, d2);
        assertEquals(d1.hashCode(), d2.hashCode());
        assertNotEquals(d1, d3);
    }
    @Test
    void toString_returnsText() {
        Description d = new Description("Hello");
        assertEquals("Hello", d.toString());
    }
}