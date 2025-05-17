package domain.droneModel;

import domain.drone.Drone;
import domain.drone.SerialNumber;
import domain.droneLanguage.DroneLanguage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class DroneModelTest {

    private DroneModel droneModel;
    private DroneType droneType;
    private WindTolerance windTolerance;

    @BeforeEach
    void setUp() {
        // Criar WindTolerance
        List<WindToleranceLevel> levels = new ArrayList<>();
        levels.add(new WindToleranceLevel(5.0, 2.0));
        levels.add(new WindToleranceLevel(10.0, 5.0));
        windTolerance = new WindTolerance(levels);

        // Criar DroneType
        droneType = new DroneType();
        droneType.setId(1L);
        droneType.setName("Quadcopter");

        // Criar DroneLanguage
        DroneLanguage droneLanguage = new DroneLanguage("Python", "3.9");

        // Criar DroneModel
        droneModel = new DroneModel(new ModelName("Model X"), "High performance drone", windTolerance, droneType, droneLanguage);
        droneModel.setId(1L);
    }

    @Test
    void testGetDroneLanguage() {
        DroneLanguage expectedLanguage = new DroneLanguage("Python", "3.9");
        DroneLanguage actualLanguage = droneModel.getDroneLanguage();

        assertEquals(expectedLanguage.getLanguageName(), actualLanguage.getLanguageName());
        assertEquals(expectedLanguage.getVersion(), actualLanguage.getVersion());
    }

    @Test
    void testSetDroneLanguage() {
        DroneLanguage newLanguage = new DroneLanguage("Java", "17");
        droneModel.setDroneLanguage(newLanguage);

        DroneLanguage actualLanguage = droneModel.getDroneLanguage();
        assertEquals(newLanguage.getLanguageName(), actualLanguage.getLanguageName());
        assertEquals(newLanguage.getVersion(), actualLanguage.getVersion());
    }

    @Test
    void testDefaultConstructor() {
        DroneModel model = new DroneModel();
        assertNull(model.getName());
        assertNull(model.getDescription());
        assertNull(model.getWindTolerance());
        assertNull(model.getDroneType());
        assertNotNull(model.getDrones());
        assertTrue(model.getDrones().isEmpty());
    }

    @Test
    void testConstructorWithParameters() {
        assertEquals("Model X", droneModel.getName().getName());
        assertEquals("High performance drone", droneModel.getDescription());
        assertEquals(windTolerance, droneModel.getWindTolerance());
        assertEquals(droneType, droneModel.getDroneType());
        assertNotNull(droneModel.getDrones());
        assertTrue(droneModel.getDrones().isEmpty());
    }

    @Test
    void testAddDrone() {
        // Criar drone
        SerialNumber serialNumber = new SerialNumber("DRN12345");
        Drone drone = new Drone(serialNumber, droneModel); // Inicialmente sem modelo

        // Adicionar drone ao modelo
        droneModel.addDrone(drone);

        // Verificar se o drone foi adicionado
        assertEquals(1, droneModel.getDrones().size());
        assertTrue(droneModel.getDrones().contains(drone));

        // Verificar se o droneModel do drone foi definido
        assertEquals(droneModel, drone.getDroneModel());
    }

    @Test
    void testRemoveDrone() {
        // Criar e adicionar drone
        SerialNumber serialNumber = new SerialNumber("DRN12345");
        Drone drone = new Drone(serialNumber, droneModel);
        droneModel.addDrone(drone);

        // Verificar se foi adicionado
        assertEquals(1, droneModel.getDrones().size());

        // Remover drone
        droneModel.removeDrone(drone);

        // Verificar se foi removido
        assertEquals(0, droneModel.getDrones().size());
        assertNull(drone.getDroneModel());
    }

    @Test
    void testGetMaxSafeWindSpeed() {
        // O valor máximo deve ser 10.0 (do último nível)
        assertEquals(10.0, droneModel.getMaxSafeWindSpeed());
    }

    @Test
    void testCalculatePositionTolerance() {
        // Tolerância para diferentes velocidades de vento
        assertEquals(2.0, droneModel.calculatePositionTolerance(4.0)); // Primeiro nível
        assertEquals(5.0, droneModel.calculatePositionTolerance(7.0)); // Segundo nível
        assertEquals(-1.0, droneModel.calculatePositionTolerance(15.0)); // Acima do máximo
    }

    @Test
    void testGetActiveDrones() {
        // Criar drones com diferentes status
        Drone activeDrone1 = new Drone(new SerialNumber("DRN123000"), droneModel);
        Drone activeDrone2 = new Drone(new SerialNumber("DRN456000"), droneModel);
        Drone brokenDrone = new Drone(new SerialNumber("DRN789000"), droneModel);
        brokenDrone.markAsBroken();

        // Adicionar drones ao modelo
        droneModel.addDrone(activeDrone1);
        droneModel.addDrone(activeDrone2);
        droneModel.addDrone(brokenDrone);

        // Verificar se apenas os drones ativos são retornados
        List<Drone> activeDrones = droneModel.getActiveDrones();
        assertEquals(2, activeDrones.size());
        assertTrue(activeDrones.contains(activeDrone1));
        assertTrue(activeDrones.contains(activeDrone2));
        assertFalse(activeDrones.contains(brokenDrone));
    }

    @Test
    void testGettersAndSetters() {
        // Testar ID
        Long id = 123L;
        droneModel.setId(id);
        assertEquals(id, droneModel.getId());

        // Testar Name
        String name = "New Model";
        droneModel.setName(new ModelName(name));
        assertEquals(name, droneModel.getName().getName());

        // Testar Description
        String description = "Updated description";
        droneModel.setDescription(description);
        assertEquals(description, droneModel.getDescription());

        // Testar WindTolerance
        List<WindToleranceLevel> newLevels = new ArrayList<>();
        newLevels.add(new WindToleranceLevel(7.0, 3.0));
        WindTolerance newWindTolerance = new WindTolerance(newLevels);
        droneModel.setWindTolerance(newWindTolerance);
        assertEquals(newWindTolerance, droneModel.getWindTolerance());

        // Testar DroneType
        DroneType newDroneType = new DroneType();
        newDroneType.setName("Hexacopter");
        droneModel.setDroneType(newDroneType);
        assertEquals(newDroneType, droneModel.getDroneType());

        // Testar Drones
        List<Drone> drones = new ArrayList<>();
        Drone drone1 = new Drone(new SerialNumber("DRN123000"), droneModel);
        Drone drone2 = new Drone(new SerialNumber("DRN456000"), droneModel);
        drones.add(drone1);
        drones.add(drone2);
        droneModel.setDrones(drones);
        assertEquals(drones, droneModel.getDrones());
    }

    @Test
    void testEquals() {
        // Mesmo ID deve ser considerado igual
        DroneModel model1 = new DroneModel();
        model1.setId(1L);

        DroneModel model2 = new DroneModel();
        model2.setId(1L);

        assertEquals(model1, model2);

        // IDs diferentes devem ser considerados diferentes
        DroneModel model3 = new DroneModel();
        model3.setId(2L);

        assertNotEquals(model1, model3);

        // Mesmo objeto deve ser igual a si mesmo
        assertEquals(droneModel, droneModel);

        // Comparação com null deve retornar false
        assertNotEquals(null, droneModel);

        // Comparação com outro tipo deve retornar false
        assertNotEquals(droneModel, "String");

        // DroneModel sem ID (null) deve ser considerado diferente de outro com ID null
        DroneModel modelNoId1 = new DroneModel();
        DroneModel modelNoId2 = new DroneModel();
        assertNotEquals(modelNoId1, modelNoId2);
    }

    @Test
    void testHashCode() {
        // Mesmos IDs devem ter o mesmo hashCode
        DroneModel model1 = new DroneModel();
        model1.setId(1L);

        DroneModel model2 = new DroneModel();
        model2.setId(1L);

        assertEquals(model1.hashCode(), model2.hashCode());

        // DroneModel sem ID deve ter hashCode 0
        DroneModel modelNoId = new DroneModel();
        assertEquals(0, modelNoId.hashCode());
    }
}