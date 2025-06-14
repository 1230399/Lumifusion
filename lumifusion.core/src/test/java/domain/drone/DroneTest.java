package domain.drone;

import domain.droneLanguage.DroneLanguage;
import domain.droneModel.*;
import domain.maintenance.MaintenanceType;
import domain.plugin.Plugin;
import domain.valueObjects.Description;
import domain.valueObjects.Designation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DroneTest {

    private final SerialNumber serialNumber = new SerialNumber("SN12355512");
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
    void ensureDroneIsCreatedWithCorrectFields() {
        Drone drone = new Drone(serialNumber, dummyModel);
        assertEquals(serialNumber, drone.getSerialNumber());
        assertEquals(dummyModel, drone.getDroneModel());
        assertEquals(DroneStatus.ACTIVE, drone.getDroneStatus());
        assertNotNull(drone.getAcquisitionDate());
    }

    @Test
    void ensureThrowsWhenSerialOrModelIsNull() {
        assertThrows(IllegalArgumentException.class, () -> new Drone(null, dummyModel));
        assertThrows(IllegalArgumentException.class, () -> new Drone(serialNumber, null));
    }

    @Test
    void ensureMarkAsBrokenChangesStatus() {
        Drone drone = new Drone(serialNumber, dummyModel);
        drone.markAsBroken();
        assertEquals(DroneStatus.BROKEN, drone.getDroneStatus());
    }

    @Test
    void ensureSendToMaintenanceSetsStatusAndDate() {
        Drone drone = new Drone(serialNumber, dummyModel);
        drone.sendToMaintenance(new MaintenanceType());
        assertEquals(DroneStatus.MAINTENANCE, drone.getDroneStatus());
        assertNotNull(drone.getMaintenanceDate());
    }

    @Test
    void ensureMarkAsActiveChangesStatus() {
        Drone drone = new Drone(serialNumber, dummyModel);
        drone.markAsActive();
        assertEquals(DroneStatus.ACTIVE, drone.getDroneStatus());
    }

    @Test
    void ensureRemoveDroneSetsStatusReasonAndDate() {
        Drone drone = new Drone(serialNumber, dummyModel);
        drone.removeDrone("Battery failure");
        assertEquals(DroneStatus.REMOVED, drone.getDroneStatus());
        assertEquals("Battery failure", drone.getRemovalReason());
        assertNotNull(drone.getRemovalDate());
    }

    @Test
    void ensureChangeDroneStatusUpdatesStatus() {
        Drone drone = new Drone(serialNumber, dummyModel);
        drone.changeDroneStatus(DroneStatus.MAINTENANCE);
        assertEquals(DroneStatus.MAINTENANCE, drone.getDroneStatus());
    }

    @Test
    void ensureChangeDroneModelUpdatesModel() {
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
    void ensureAddRemovalReasonSetsReason() {
        Drone drone = new Drone(serialNumber, dummyModel);
        drone.addRemovalReason(new RemovalReason("Lost signal"));
        assertEquals("Lost signal", drone.getRemovalReason());
    }

    @Test
    void ensureChangeRemovalDateSetsDate() {
        Drone drone = new Drone(serialNumber, dummyModel);
        LocalDateTime now = LocalDateTime.now();
        drone.changeRemovalDate(now);
        assertEquals(now, drone.getRemovalDate());
    }

    @Test
    void ensureEqualsAndHashCodeWork() {
        Drone d1 = new Drone(new SerialNumber("SAME121212"), dummyModel);
        Drone d2 = new Drone(new SerialNumber("SAME121212"), dummyModel);
        assertEquals(d1, d2);
        assertEquals(d1.hashCode(), d2.hashCode());
    }


    @Test
    void ensureRestoreFromMaintenancePreservesOtherDroneProperties() {
        Drone drone = new Drone(serialNumber, dummyModel);
        drone.sendToMaintenance(new MaintenanceType());

        String originalSerialNumber = drone.getSerialNumber().getSerialValue();
        DroneModel originalModel = drone.getDroneModel();

        drone.restoreFromMaintenance();

        assertEquals(originalSerialNumber, drone.getSerialNumber().getSerialValue());
        assertEquals(originalModel, drone.getDroneModel());
    }


    @Test
    void ensureCannotRestoreFromMaintenanceWhenNotInMaintenance() {
        Drone drone = new Drone(serialNumber, dummyModel);
        drone.markAsActive();
        assertThrows(IllegalStateException.class, drone::restoreFromMaintenance);
    }

    @Test
    void ensureMultipleMaintenanceRestoreCyclesWorkCorrectly() {
        Drone drone = new Drone(serialNumber, dummyModel);
        MaintenanceType maintenance1 = new MaintenanceType();
        MaintenanceType maintenance2 = new MaintenanceType();

        drone.sendToMaintenance(maintenance1);
        assertEquals(DroneStatus.MAINTENANCE, drone.getDroneStatus());

        drone.restoreFromMaintenance();
        assertEquals(DroneStatus.ACTIVE, drone.getDroneStatus());

        drone.sendToMaintenance(maintenance2);
        assertEquals(DroneStatus.MAINTENANCE, drone.getDroneStatus());

        drone.restoreFromMaintenance();
        assertEquals(DroneStatus.ACTIVE, drone.getDroneStatus());
        assertNull(drone.getMaintenanceType());
    }

}

