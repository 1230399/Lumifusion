package domain.droneModel;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class DroneTypeTest {

    @Test
    void testDefaultConstructor() {
        DroneType droneType = new DroneType();
        assertNull(droneType.getId());
        assertNull(droneType.getName());
    }

    @Test
    void testGettersAndSetters() {
        DroneType droneType = new DroneType();

        // Testar ID
        Long id = 123L;
        droneType.setId(id);
        assertEquals(id, droneType.getId());

        // Testar Name
        String name = "Quadcopter";
        droneType.setName(name);
        assertEquals(name, droneType.getName());
    }

    @Test
    void testConstructorWithNameAndDescription() {
        String name = "Test Drone";
        String description = "Test Description";
        DroneType droneType = new DroneType(name, description);

        assertEquals(name, droneType.getName());
        assertEquals(description, droneType.getDescription());
    }

    @Test
    void testEqualsAndHashCode() {
        DroneType droneType1 = new DroneType("Drone1", "Description1");
        DroneType droneType2 = new DroneType("Drone1", "Description1");
        DroneType droneType3 = new DroneType("Drone2", "Description2");

        assertTrue(droneType1.equals(droneType2));
        assertFalse(droneType1.equals(droneType3));
        assertFalse(droneType1.equals(null));
        assertFalse(droneType1.equals(new Object()));

        assertEquals(droneType1.hashCode(), droneType2.hashCode());
        assertNotEquals(droneType1.hashCode(), droneType3.hashCode());
    }


    @Test
    void testNullValues() {
        assertThrows(IllegalArgumentException.class, () -> new DroneType(null, "test"));
        assertThrows(IllegalArgumentException.class, () -> new DroneType("test", null));
        assertThrows(IllegalArgumentException.class, () -> new DroneType(null, null));
    }

    @Test
    void testEmptyValues() {
        assertThrows(IllegalArgumentException.class, () -> new DroneType("", ""));
        assertThrows(IllegalArgumentException.class, () -> new DroneType("test", ""));
        assertThrows(IllegalArgumentException.class, () -> new DroneType("", "test"));
    }
}