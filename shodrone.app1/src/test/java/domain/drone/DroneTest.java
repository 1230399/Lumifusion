package domain.drone;

import domain.droneLanguage.DroneLanguage;
import domain.droneModel.DroneModel;
import domain.droneModel.DroneType;
import domain.droneModel.WindTolerance;
import domain.droneModel.WindToleranceLevel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class DroneTest {

    private Drone drone;
    private SerialNumber serialNumber;
    private DroneModel droneModel;

    @BeforeEach
    void setUp() {
        // Criar objetos necessários para os testes
        serialNumber = new SerialNumber("DRN12345");

        // Criar WindTolerance para o DroneModel
        List<WindToleranceLevel> levels = new ArrayList<>();
        levels.add(new WindToleranceLevel(5.0, 2.0));
        levels.add(new WindToleranceLevel(10.0, 5.0));
        levels.add(new WindToleranceLevel(15.0, 8.0));
        WindTolerance windTolerance = new WindTolerance(levels);

        // Criar DroneType
        DroneType droneType = new DroneType();
        droneType.setId(1L);
        droneType.setName("Quadcopter");

        DroneLanguage droneLanguage = new DroneLanguage("Python", "3.9");

        // Criar DroneModel
        droneModel = new DroneModel("Model X", "High performance drone", windTolerance, droneType, droneLanguage);
        droneModel.setId(1L);

        // Criar Drone
        drone = new Drone(serialNumber, droneModel);
    }

    @Test
    void testConstructor() {
        // Verificar se o construtor inicializa corretamente
        assertEquals(serialNumber, drone.getSerialNumber());
        assertEquals(droneModel, drone.getDroneModel());
        assertEquals(DroneStatus.ACTIVE, drone.getDroneStatus());
    }

    @Test
    void testDefaultConstructor() {
        // Testar construtor padrão
        Drone defaultDrone = new Drone();
        assertEquals(DroneStatus.ACTIVE, defaultDrone.getDroneStatus());
        assertNotNull(defaultDrone.getAcquisitionDate());
    }

    @Test
    void testMarkAsBroken() {
        drone.markAsBroken();
        assertEquals(DroneStatus.BROKEN, drone.getDroneStatus());
    }

    @Test
    void testSendToMaintenance() {
        drone.sendToMaintenance();
        assertEquals(DroneStatus.MAINTENANCE, drone.getDroneStatus());
        assertNotNull(drone.getMaintenanceDate());
    }

    @Test
    void testMarkAsActive() {
        // Primeiro mudar para outro status
        drone.markAsBroken();
        assertEquals(DroneStatus.BROKEN, drone.getDroneStatus());

        // Depois marcar como ativo
        drone.markAsActive();
        assertEquals(DroneStatus.ACTIVE, drone.getDroneStatus());
    }

    @Test
    void testRemoveDrone() {
        String reason = "End of life cycle";
        drone.removeDrone(reason);

        assertEquals(DroneStatus.REMOVED, drone.getDroneStatus());
        assertEquals(reason, drone.getRemovalReason());
        assertNotNull(drone.getRemovalDate());
    }

    @Test
    void testGettersAndSetters() {
        // Testar ID
        Long id = 123L;
        drone.setId(id);
        assertEquals(id, drone.getId());

        // Testar SerialNumber
        SerialNumber newSerialNumber = new SerialNumber("DRN54321");
        drone.setSerialNumber(newSerialNumber);
        assertEquals(newSerialNumber, drone.getSerialNumber());

        // Testar DroneStatus
        drone.setDroneStatus(DroneStatus.BROKEN);
        assertEquals(DroneStatus.BROKEN, drone.getDroneStatus());

        // Testar DroneModel
        DroneType newDroneType = new DroneType();
        newDroneType.setName("Hexacopter");

        List<WindToleranceLevel> newLevels = new ArrayList<>();
        newLevels.add(new WindToleranceLevel(7.0, 3.0));
        WindTolerance newWindTolerance = new WindTolerance(newLevels);

        DroneModel newDroneModel = new DroneModel("Model Y", "New drone model", newWindTolerance, newDroneType, new DroneLanguage("Python", "3.9"));
        drone.setDroneModel(newDroneModel);
        assertEquals(newDroneModel, drone.getDroneModel());

        // Testar RemovalReason
        String removalReason = "Damaged beyond repair";
        drone.setRemovalReason(new RemovalReason(removalReason));
        assertEquals(removalReason, drone.getRemovalReason());

        // Testar RemovalDate
        LocalDateTime removalDate = LocalDateTime.now().minusDays(1);
        drone.setRemovalDate(removalDate);
        assertEquals(removalDate, drone.getRemovalDate());

        // Testar MaintenanceDate
        LocalDateTime maintenanceDate = LocalDateTime.now().minusHours(5);
        drone.setMaintenanceDate(maintenanceDate);
        assertEquals(maintenanceDate, drone.getMaintenanceDate());

        // Testar AcquisitionDate
        LocalDateTime acquisitionDate = LocalDateTime.now().minusMonths(2);
        drone.setAcquisitionDate(acquisitionDate);
        assertEquals(acquisitionDate, drone.getAcquisitionDate());
    }

    @Test
    void testEquals() {
        // Mesmo serial number deve ser igual
        Drone drone1 = new Drone(serialNumber, droneModel);
        Drone drone2 = new Drone(serialNumber, droneModel);
        assertEquals(drone1, drone2);

        // Diferentes serial numbers devem ser diferentes
        SerialNumber differentSerialNumber = new SerialNumber("DRN99999");
        Drone drone3 = new Drone(differentSerialNumber, droneModel);
        assertNotEquals(drone1, drone3);

        // Mesmo objeto deve ser igual a si mesmo
        assertEquals(drone, drone);

        // Comparar com null deve retornar false
        assertNotEquals(null, drone);

        // Comparar com objeto de outro tipo deve retornar false
        assertNotEquals(drone, "String");
    }

    @Test
    void testHashCode() {
        // Drones com o mesmo serial number devem ter o mesmo hashCode
        Drone drone1 = new Drone(serialNumber, droneModel);
        Drone drone2 = new Drone(serialNumber, droneModel);
        assertEquals(drone1.hashCode(), drone2.hashCode());

        // Drones com diferentes serial numbers devem ter hashCodes diferentes
        SerialNumber differentSerialNumber = new SerialNumber("DRN99999");
        Drone drone3 = new Drone(differentSerialNumber, droneModel);
        assertNotEquals(drone1.hashCode(), drone3.hashCode());
    }
}