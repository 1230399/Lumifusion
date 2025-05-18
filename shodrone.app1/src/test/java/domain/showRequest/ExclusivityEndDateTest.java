package domain.showRequest;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ExclusivityEndDateTest {

    @Test
    void constructor_nullDate_throws() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> new ExclusivityEndDate(null));
        assertEquals("Exclusivity end date cannot be null", ex.getMessage());
    }

    @Test
    void isActive_beforeAfterToday() {
        ExclusivityEndDate past = new ExclusivityEndDate(LocalDate.now().minusDays(1));
        ExclusivityEndDate future = new ExclusivityEndDate(LocalDate.now().plusDays(1));

        assertFalse(past.isActive());
        assertTrue(future.isActive());
    }

    @Test
    void equalsAndHashCode() {
        ExclusivityEndDate d1 = new ExclusivityEndDate(LocalDate.of(2025, 6, 1));
        ExclusivityEndDate d2 = new ExclusivityEndDate(LocalDate.of(2025, 6, 1));
        ExclusivityEndDate d3 = new ExclusivityEndDate(LocalDate.of(2025, 7, 1));

        assertEquals(d1, d2);
        assertEquals(d1.hashCode(), d2.hashCode());
        assertNotEquals(d1, d3);
    }
    @Test
    void toString_returnsIsoDate() {
        LocalDate date = LocalDate.of(2025, 12, 25);
        ExclusivityEndDate endDate = new ExclusivityEndDate(date);
        assertEquals("2025-12-25", endDate.toString());
    }
}