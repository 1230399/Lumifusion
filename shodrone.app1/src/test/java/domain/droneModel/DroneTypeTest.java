package domain.droneModel;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DroneTypeTest {

    @Test
    void ensure_CreatesValidDroneType() {
        DroneType type = new DroneType("Quadcopter", "Fast and agile");
        assertEquals("Quadcopter", type.getName());
        assertEquals("Fast and agile", type.getDescription());
    }

    @Test
    void ensure_ThrowsExceptionIfNameIsEmpty() {
        assertThrows(IllegalArgumentException.class, () -> new DroneType("", "desc"));
    }

    @Test
    void ensure_EqualsIfSameName() {
        DroneType type1 = new DroneType("Quadcopter", "desc1");
        DroneType type2 = new DroneType("Quadcopter", "desc2");
        assertEquals(type1, type2);
    }

    @Test
    void ensure_HashCodeSameIfNameSame() {
        DroneType type1 = new DroneType("Quadcopter", "desc1");
        DroneType type2 = new DroneType("Quadcopter", "desc2");
        assertEquals(type1.hashCode(), type2.hashCode());
    }
}
