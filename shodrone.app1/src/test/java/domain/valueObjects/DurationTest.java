package domain.valueObjects;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DurationTest {

    @Test
    void constructor_nonPositiveOrTooLong_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> new Duration(0));
        assertThrows(IllegalArgumentException.class,
                () -> new Duration(86401));
    }

    @Test
    void fromMinutes_andGetMinutes() {
        Duration d = Duration.fromMinutes(30);
        assertEquals(30.0, d.getMinutes());
    }

    @Test
    void equalsAndHashCode() {
        Duration d1 = new Duration(120);
        Duration d2 = new Duration(120);
        Duration d3 = new Duration(180);

        assertEquals(d1, d2);
        assertEquals(d1.hashCode(), d2.hashCode());
        assertNotEquals(d1, d3);
    }
}