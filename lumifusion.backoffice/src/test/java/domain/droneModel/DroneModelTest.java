package domain.droneModel;

import domain.drone.Drone;
import domain.drone.SerialNumber;
import domain.droneLanguage.DroneLanguage;
import domain.valueObjects.Description;
import domain.valueObjects.G4File;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import services.plugins.model.Plugin;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DroneModelTest {

    private DroneModel dummyModel;

    @BeforeEach
    void setUp() {
        List<WindToleranceLevel> levels = new ArrayList<>();
        levels.add(new WindToleranceLevel(10.0, 25));
        WindTolerance t = new WindTolerance(levels);
        dummyModel = new DroneModel(
                new ModelName("Model X"),
                new Description("Good drone"),
                t,
                new DroneType("Quadcopter", "Something"),
                new DroneLanguage("EN", "2", new Plugin())
        );
    }

    @Test
    void enxureGetNameReturnsCorrectValue() {
        assertEquals("Model X", dummyModel.getName().getName());
    }

    @Test
    void enxureGetDescriptionReturnsCorrectValue() {
        assertEquals("Good drone", dummyModel.getDescription().getText());
    }

    @Test
    void enxureGetWindToleranceReturnsObject() {
        assertNotNull(dummyModel.getWindTolerance());
    }

    @Test
    void enxureGetDroneTypeReturnsCorrectObject() {
        assertEquals("Quadcopter", dummyModel.getDroneType().getName());
    }

    @Test
    void enxureGetDronesInitiallyEmpty() {
        assertTrue(dummyModel.getDrones().isEmpty());
    }

    @Test
    void enxureAddDroneAddsDroneCorrectly() {
        Drone drone = new Drone(new SerialNumber("1234AAAAAA"), dummyModel);
        dummyModel.addDrone(drone);
        assertTrue(dummyModel.getDrones().contains(drone));
        assertEquals(dummyModel, drone.getDroneModel());
    }

    @Test
    void enxureRemoveDroneRemovesDroneCorrectly() {
        Drone drone = new Drone(new SerialNumber("5678AAAADX"), dummyModel);
        dummyModel.addDrone(drone);
        dummyModel.removeDrone(drone);
        assertFalse(dummyModel.getDrones().contains(drone));
        assertNull(drone.getDroneModel());
    }

    @Test
    void enxureCalculatePositionToleranceReturnsCorrectValue() {
        double tolerance = dummyModel.calculatePositionTolerance(9.0); // menor que o nível
        assertTrue(tolerance >= 0);
    }

    @Test
    void enxureEqualsTrueWhenSameId() throws Exception {
        DroneModel model2 = new DroneModel(
                new ModelName("Other"),
                new Description("Another"),
                dummyModel.getWindTolerance(),
                dummyModel.getDroneType(), new DroneLanguage("PT", "12.2", new Plugin())
        );

        var field = DroneModel.class.getDeclaredField("id");
        field.setAccessible(true);
        field.set(dummyModel, 1L);
        field.set(model2, 1L);

        assertEquals(dummyModel, model2);
        assertEquals(dummyModel.hashCode(), model2.hashCode());
    }

    @Test
    void enxureEqualsFalseForDifferentType() {
        assertNotEquals(dummyModel, "not a model");
    }

    @Test
    void enxureEqualsFalseWhenIdDiffers() throws Exception {
        DroneModel other = new DroneModel(
                new ModelName("Other"),
                new Description("Another"),
                dummyModel.getWindTolerance(),
                dummyModel.getDroneType(), new DroneLanguage("PT", "12.2",  new Plugin())
        );

        var field = DroneModel.class.getDeclaredField("id");
        field.setAccessible(true);
        field.set(dummyModel, 1L);
        field.set(other, 2L);

        assertNotEquals(dummyModel, other);
    }

    // Accepts a valid ModelName object for the name parameter
    @Test
    public void test_accepts_valid_model_name() {
        // Arrange
        ModelName name = new ModelName("Mavic Air");
        String description = "Compact drone for travel";
        List<WindToleranceLevel> levels = new ArrayList<>();
        levels.add(new WindToleranceLevel(4.0, 0.3));
        WindTolerance windTolerance = new WindTolerance(levels);
        DroneType droneType = new DroneType("Quadcopter", "Four-rotor drone");
        DroneLanguage droneLanguage = new DroneLanguage("DronePython", "1.0",  new Plugin());

        // Act
        DroneModel droneModel = new DroneModel(name, new Description(description), windTolerance, droneType, droneLanguage);

        // Assert
        assertEquals("Mavic Air", droneModel.getName().getName());
        assertNotNull(droneModel.getName());
        assertEquals(name, droneModel.getName());
    }

    // Throws IllegalArgumentException when name is null
    @Test
    public void test_throws_exception_when_name_is_null() {
        // Arrange
        ModelName name = null;
        String description = "Professional drone";
        List<WindToleranceLevel> levels = new ArrayList<>();
        levels.add(new WindToleranceLevel(5.0, 0.5));
        WindTolerance windTolerance = new WindTolerance(levels);
        DroneType droneType = new DroneType("Quadcopter", "Four-rotor drone");
        DroneLanguage droneLanguage = new DroneLanguage("DronePython", "1.0",  new Plugin());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new DroneModel(name, new Description(description), windTolerance, droneType, droneLanguage)
        );

        assertEquals("Name cannot be null or empty.", exception.getMessage());
    }

    // Throws IllegalArgumentException when description is null
    @Test
    public void test_throws_exception_when_description_is_null() {
        // Arrange
        ModelName name = new ModelName("Phantom");
        String description = null;
        List<WindToleranceLevel> levels = new ArrayList<>();
        levels.add(new WindToleranceLevel(5.0, 0.5));
        WindTolerance windTolerance = new WindTolerance(levels);
        DroneType droneType = new DroneType("Quadcopter", "Four-rotor drone");
        DroneLanguage droneLanguage = new DroneLanguage("DronePython", "1.0",  new Plugin());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new DroneModel(name, new Description(description), windTolerance, droneType, droneLanguage)
        );

        assertEquals("Description cannot be null or empty", exception.getMessage());
    }

    // Throws IllegalArgumentException when description is empty
    @Test
    public void test_throws_exception_when_description_is_empty() {
        // Arrange
        ModelName name = new ModelName("Phantom");
        String description = "";
        List<WindToleranceLevel> levels = new ArrayList<>();
        levels.add(new WindToleranceLevel(5.0, 0.5));
        WindTolerance windTolerance = new WindTolerance(levels);
        DroneType droneType = new DroneType("Quadcopter", "Four-rotor drone");
        DroneLanguage droneLanguage = new DroneLanguage("DronePython", "1.0",  new Plugin());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new DroneModel(name, new Description(description), windTolerance, droneType, droneLanguage)
        );

        assertEquals("Description cannot be null or empty", exception.getMessage());
    }

}
