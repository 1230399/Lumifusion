package domain.showProposal;

import domain.droneLanguage.DroneLanguage;
import domain.droneModel.*;
import domain.valueObjects.Description;
import domain.valueObjects.G4File;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DroneTypeModelTest {

    private DroneModel droneModel;
    private String validType;

    @BeforeEach
    void setUp() {
        // Create a sample DroneModel for testing
        ModelName modelName = new ModelName("DJI Mini");
        Description droneDescription = new Description("Compact drone");
        List<WindToleranceLevel> windToleranceLevels = new ArrayList<>();
        windToleranceLevels.add(new WindToleranceLevel(249.0, 40.9));
        WindTolerance windTolerance = new WindTolerance(windToleranceLevels);
        DroneType droneType = new DroneType("name", "dec");
        DroneLanguage droneLanguage = new DroneLanguage("name", "3.4", new G4File());

        droneModel = new DroneModel(modelName, droneDescription, windTolerance, droneType, droneLanguage);
        validType = "LED";
    }

    @Test
    void ensureValidDroneTypeModelIsCreatedSuccessfully() {
        // Act
        DroneTypeModel droneTypeModel = new DroneTypeModel(droneModel, validType);

        // Assert
        assertEquals(droneModel, droneTypeModel.getDroneModel());
        assertEquals(validType, droneTypeModel.getType());
    }

    @Test
    void ensureNullDroneModelThrowsIllegalArgumentException() {
        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new DroneTypeModel(null, validType)
        );

        assertTrue(exception.getMessage().contains("Invalid drone model or type"));
    }

    @Test
    void ensureNullTypeThrowsIllegalArgumentException() {
        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new DroneTypeModel(droneModel, null)
        );

        assertTrue(exception.getMessage().contains("Invalid drone model or type"));
    }

    @Test
    void ensureBothNullParametersThrowIllegalArgumentException() {
        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new DroneTypeModel(null, null)
        );

        assertTrue(exception.getMessage().contains("Invalid drone model or type"));
    }

    @Test
    void ensureEmptyTypeIsAccepted() {
        // Arrange
        String emptyType = "";

        // Act
        DroneTypeModel droneTypeModel = new DroneTypeModel(droneModel, emptyType);

        // Assert
        assertEquals(droneModel, droneTypeModel.getDroneModel());
        assertEquals(emptyType, droneTypeModel.getType());
    }

    @Test
    void ensureDifferentTypeValuesAreAccepted() {
        // Arrange
        String[] types = {"LED", "Camera", "Speaker", "Sensor", "Light Strip"};

        // Act & Assert
        for (String type : types) {
            DroneTypeModel droneTypeModel = new DroneTypeModel(droneModel, type);
            assertEquals(droneModel, droneTypeModel.getDroneModel());
            assertEquals(type, droneTypeModel.getType());
        }
    }

    @Test
    void ensureTwoDroneTypeModelsWithSameDataAreEqual() {
        // Arrange
        DroneTypeModel droneTypeModel1 = new DroneTypeModel(droneModel, validType);
        DroneTypeModel droneTypeModel2 = new DroneTypeModel(droneModel, validType);

        // Act & Assert
        assertEquals(droneTypeModel1, droneTypeModel2);
        assertEquals(droneTypeModel1.hashCode(), droneTypeModel2.hashCode());
    }

    @Test
    void ensureDroneTypeModelIsEqualToItself() {
        // Arrange
        DroneTypeModel droneTypeModel = new DroneTypeModel(droneModel, validType);

        // Act & Assert
        assertEquals(droneTypeModel, droneTypeModel);
    }

    @Test
    void ensureDroneTypeModelIsNotEqualToNull() {
        // Arrange
        DroneTypeModel droneTypeModel = new DroneTypeModel(droneModel, validType);

        // Act & Assert
        assertNotEquals(droneTypeModel, null);
    }

    @Test
    void ensureDroneTypeModelIsNotEqualToDifferentClass() {
        // Arrange
        DroneTypeModel droneTypeModel = new DroneTypeModel(droneModel, validType);
        String otherObject = "Not a DroneTypeModel";

        // Act & Assert
        assertNotEquals(droneTypeModel, otherObject);
    }

    @Test
    void ensureDroneTypeModelsWithDifferentTypesAreNotEqual() {
        // Arrange
        DroneTypeModel droneTypeModel1 = new DroneTypeModel(droneModel, "LED");
        DroneTypeModel droneTypeModel2 = new DroneTypeModel(droneModel, "Camera");

        // Act & Assert
        assertNotEquals(droneTypeModel1, droneTypeModel2);
        assertNotEquals(droneTypeModel1.hashCode(), droneTypeModel2.hashCode());
    }

    @Test
    void ensureDroneTypeModelsWithBothDifferentFieldsAreNotEqual() {
        // Arrange
        ModelName differentModelName = new ModelName("DJI Phantom");
        Description differentDescription = new Description("Heavy duty drone");
        List<WindToleranceLevel> windToleranceLevels = new ArrayList<>();
        windToleranceLevels.add(new WindToleranceLevel(300.0, 50.0));
        WindTolerance differentWindTolerance = new WindTolerance(windToleranceLevels);
        DroneType differentDroneType = new DroneType("nameergsdf", "dec");
        DroneLanguage differentDroneLanguage = new DroneLanguage("eurgoug4", "3.4", new G4File());

        DroneModel differentDroneModel = new DroneModel(differentModelName, differentDescription,
                differentWindTolerance, differentDroneType, differentDroneLanguage);

        DroneTypeModel droneTypeModel1 = new DroneTypeModel(droneModel, "LED");
        DroneTypeModel droneTypeModel2 = new DroneTypeModel(differentDroneModel, "Camera");

        // Act & Assert
        assertNotEquals(droneTypeModel1, droneTypeModel2);
        assertNotEquals(droneTypeModel1.hashCode(), droneTypeModel2.hashCode());
    }

    @Test
    void ensureHashCodeConsistency() {
        // Arrange
        DroneTypeModel droneTypeModel = new DroneTypeModel(droneModel, validType);

        // Act
        int hashCode1 = droneTypeModel.hashCode();
        int hashCode2 = droneTypeModel.hashCode();

        // Assert
        assertEquals(hashCode1, hashCode2);
    }

    @Test
    void ensureGettersReturnCorrectValues() {
        // Arrange
        String testType = "Sensor";
        DroneTypeModel droneTypeModel = new DroneTypeModel(droneModel, testType);

        // Act & Assert
        assertEquals(droneModel, droneTypeModel.getDroneModel());
        assertEquals(testType, droneTypeModel.getType());
    }
}