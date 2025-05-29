package domain.droneModel;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WindToleranceTest {

    @Test
    void ensure_CreatesValidWindToleranceAndSorts() {
        List<WindToleranceLevel> levels = List.of(
                new WindToleranceLevel(15, 0.5),
                new WindToleranceLevel(10, 0.9)
        );

        WindTolerance tolerance = new WindTolerance(new ArrayList<>(levels));
        assertEquals(2, tolerance.getLevels().size());
        assertEquals(10.0, tolerance.getLevels().get(0).getMaxWindSpeed());
    }

    @Test
    void ensure_ThrowsExceptionIfListEmpty() {
        assertThrows(IllegalArgumentException.class, () -> new WindTolerance(new ArrayList<>()));
    }

    @Test
    void ensure_ReturnsCorrectToleranceForWindSpeed() {
        List<WindToleranceLevel> levels = List.of(
                new WindToleranceLevel(10, 0.9),
                new WindToleranceLevel(15, 0.5)
        );
        WindTolerance tolerance = new WindTolerance(new ArrayList<>(levels));
        assertEquals(0.9, tolerance.calculateTolerance(8));
        assertEquals(0.5, tolerance.calculateTolerance(13));
        assertEquals(-1, tolerance.calculateTolerance(20));
    }

    @Test
    void ensure_GetsMaxSafeWindSpeed() {
        List<WindToleranceLevel> levels = List.of(
                new WindToleranceLevel(10, 0.9),
                new WindToleranceLevel(15, 0.5)
        );
        WindTolerance tolerance = new WindTolerance(new ArrayList<>(levels));

        double maxWindSpeed = tolerance.calculateTolerance(8);
        assertEquals(0.9, maxWindSpeed);

    }

    // Returns the maximum wind speed from the last level in a sorted list of levels
    @Test
    public void test_returns_max_wind_speed_from_last_level() {
        List<WindToleranceLevel> levels = new ArrayList<>();
        levels.add(new WindToleranceLevel(5.0, 0.8));
        levels.add(new WindToleranceLevel(10.0, 0.6));
        levels.add(new WindToleranceLevel(15.0, 0.4));

        WindTolerance windTolerance = new WindTolerance(levels);

        assertEquals(15.0, windTolerance.getMaxSafeWindSpeed(), 0.001);
    }
}
