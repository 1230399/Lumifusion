package domain.showRequest;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NumberOfDronesTest {

    @Test
    void constructor_zeroOrNegative_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> new NumberOfDrones(0));
        assertThrows(IllegalArgumentException.class,
                () -> new NumberOfDrones(-5));
    }

    @Test
    void equalsAndHashCode() {
        NumberOfDrones n1 = new NumberOfDrones(3);
        NumberOfDrones n2 = new NumberOfDrones(3);
        NumberOfDrones n3 = new NumberOfDrones(5);

        assertEquals(n1, n2);
        assertEquals(n1.hashCode(), n2.hashCode());
        assertNotEquals(n1, n3);
    }
}