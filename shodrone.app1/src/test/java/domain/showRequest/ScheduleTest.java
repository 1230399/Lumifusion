package domain.showRequest;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

class ScheduleTest {

    @Test
    void constructor_nullDateOrTime_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> new Schedule(null, LocalTime.NOON));
        assertThrows(IllegalArgumentException.class,
                () -> new Schedule(LocalDate.now(), null));
    }

    @Test
    void equalsAndHashCode() {
        Schedule s1 = new Schedule(LocalDate.of(2025, 1, 1), LocalTime.of(10, 0));
        Schedule s2 = new Schedule(LocalDate.of(2025, 1, 1), LocalTime.of(10, 0));
        Schedule s3 = new Schedule(LocalDate.of(2025, 1, 2), LocalTime.of(11, 0));

        assertEquals(s1, s2);
        assertEquals(s1.hashCode(), s2.hashCode());
        assertNotEquals(s1, s3);
    }
}