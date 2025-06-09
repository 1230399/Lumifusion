package domain.drone;

import domain.droneLanguage.DroneLanguage;
import domain.droneModel.*;
import domain.maintenance.MaintenanceType;
import domain.valueObjects.Description;
import domain.valueObjects.G4File;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import services.plugins.model.Plugin;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DroneTest {

    private DroneModel dummyModel;

    private final SerialNumber serialNumber = new SerialNumber("SN12355512");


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
    void enxureDroneIsCreatedWithCorrectFields() {
        Drone drone = new Drone(serialNumber, dummyModel);
        assertEquals(serialNumber, drone.getSerialNumber());
        assertEquals(dummyModel, drone.getDroneModel());
        assertEquals(DroneStatus.ACTIVE, drone.getDroneStatus());
        assertNotNull(drone.getAcquisitionDate());
    }

    @Test
    void enxureThrowsWhenSerialOrModelIsNull() {
        assertThrows(IllegalArgumentException.class, () -> new Drone(null, dummyModel));
        assertThrows(IllegalArgumentException.class, () -> new Drone(serialNumber, null));
    }

    @Test
    void enxureMarkAsBrokenChangesStatus() {
        Drone drone = new Drone(serialNumber, dummyModel);
        drone.markAsBroken();
        assertEquals(DroneStatus.BROKEN, drone.getDroneStatus());
    }

    @Test
    void enxureSendToMaintenanceSetsStatusAndDate() {
        Drone drone = new Drone(serialNumber, dummyModel);
        drone.sendToMaintenance(new MaintenanceType());
        assertEquals(DroneStatus.MAINTENANCE, drone.getDroneStatus());
        assertNotNull(drone.getMaintenanceDate());
    }

    @Test
    void enxureMarkAsActiveChangesStatus() {
        Drone drone = new Drone(serialNumber, dummyModel);
        drone.markAsActive();
        assertEquals(DroneStatus.ACTIVE, drone.getDroneStatus());
    }

    @Test
    void enxureRemoveDroneSetsStatusReasonAndDate() {
        Drone drone = new Drone(serialNumber, dummyModel);
        drone.removeDrone("Battery failure");
        assertEquals(DroneStatus.REMOVED, drone.getDroneStatus());
        assertEquals("Battery failure", drone.getRemovalReason());
        assertNotNull(drone.getRemovalDate());
    }

    @Test
    void enxureChangeDroneStatusUpdatesStatus() {
        Drone drone = new Drone(serialNumber, dummyModel);
        drone.changeDroneStatus(DroneStatus.MAINTENANCE);
        assertEquals(DroneStatus.MAINTENANCE, drone.getDroneStatus());
    }

    @Test
    void enxureChangeDroneModelUpdatesModel() {
        Drone drone = new Drone(serialNumber, dummyModel);

        List<WindToleranceLevel> levels = new ArrayList<>();
        levels.add(new WindToleranceLevel(10.0, 25));
        WindTolerance t = new WindTolerance(levels);
        DroneModel newModel = new DroneModel(
                new ModelName("Model Y"),
                new Description("New description"),
                t,
                new DroneType("Hexacopter", "coisa"),
                new DroneLanguage("PT", "qualquer cpia", new Plugin())
        );
        drone.changeDroneModel(newModel);
        assertEquals(newModel, drone.getDroneModel());
    }

    @Test
    void enxureAddRemovalReasonSetsReason() {
        Drone drone = new Drone(serialNumber, dummyModel);
        drone.addRemovalReason(new RemovalReason("Lost signal"));
        assertEquals("Lost signal", drone.getRemovalReason());
    }

    @Test
    void enxureChangeRemovalDateSetsDate() {
        Drone drone = new Drone(serialNumber, dummyModel);
        LocalDateTime now = LocalDateTime.now();
        drone.changeRemovalDate(now);
        assertEquals(now, drone.getRemovalDate());
    }

    @Test
    void enxureEqualsAndHashCodeWork() {
        Drone d1 = new Drone(new SerialNumber("SAME121212"), dummyModel);
        Drone d2 = new Drone(new SerialNumber("SAME121212"), dummyModel);
        assertEquals(d1, d2);
        assertEquals(d1.hashCode(), d2.hashCode());
    }

    @Test
    void enxureEqualsReturnsFalseForDifferentType() {
        Drone drone = new Drone(serialNumber, dummyModel);
        assertNotEquals(drone, "not a drone");
    }
}
