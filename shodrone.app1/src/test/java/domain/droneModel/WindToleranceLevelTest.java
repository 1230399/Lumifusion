package domain.droneModel;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class WindToleranceLevelTest {

    @Test
    void testConstructor() {
        double maxWindSpeed = 10.0;
        double tolerance = 5.0;

        WindToleranceLevel level = new WindToleranceLevel(maxWindSpeed, tolerance);

        assertEquals(maxWindSpeed, level.getMaxWindSpeed());
        assertEquals(tolerance, level.getTolerance());
    }

    @Test
    void testDefaultConstructor() {
        WindToleranceLevel level = new WindToleranceLevel();

        assertEquals(0.0, level.getMaxWindSpeed());
        assertEquals(0.0, level.getTolerance());
    }

    @Test
    void testGettersAndSetters() {
        WindToleranceLevel level = new WindToleranceLevel();

        // Testar setMaxWindSpeed
        double maxWindSpeed = 15.0;
        level.setMaxWindSpeed(maxWindSpeed);
        assertEquals(maxWindSpeed, level.getMaxWindSpeed());

        // Testar setTolerance
        double tolerance = 7.5;
        level.setTolerance(tolerance);
        assertEquals(tolerance, level.getTolerance());
    }
}