package domain.showRequest;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GeolocationTest {

    @Test
    void constructor_invalidLatitude_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> new Geolocation(-91, 0));
    }

    @Test
    void constructor_invalidLongitude_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> new Geolocation(0, 181));
    }

    @Test
    void equalsAndHashCode() {
        Geolocation g1 = new Geolocation(10.0, 20.0);
        Geolocation g2 = new Geolocation(10.0, 20.0);
        Geolocation g3 = new Geolocation(15.0, 25.0);

        assertEquals(g1, g2);
        assertEquals(g1.hashCode(), g2.hashCode());
        assertNotEquals(g1, g3);
    }
}