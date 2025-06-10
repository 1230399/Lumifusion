package domain.droneModel;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WindToleranceLevelTest {

    @Test
    void ensure_CreatesValidLevel() {
        WindToleranceLevel level = new WindToleranceLevel(10.0, 0.8);
        assertEquals(10.0, level.getMaxWindSpeed());
        assertEquals(0.8, level.getTolerance());
    }
}
