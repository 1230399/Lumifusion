package domain.showProposal;

import domain.catalogue.Figure;
import domain.droneLanguage.DroneLanguage;
import domain.droneModel.*;
import domain.valueObjects.Description;
import domain.valueObjects.G4File;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AssociatedFigureTest {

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
        AssociatedFigure associatedFigure = new AssociatedFigure(droneModel, validType, new Figure(), 0);

        // Assert
        assertEquals(droneModel, associatedFigure.getDroneModel());
        assertEquals(validType, associatedFigure.getType());
    }

    @Test
    void ensureNullDroneModelThrowsIllegalArgumentException() {
        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new AssociatedFigure(null, validType, new Figure(), 0)
        );

        assertTrue(exception.getMessage().contains("Invalid drone model or type"));
    }

    @Test
    void ensureNullTypeThrowsIllegalArgumentException() {
        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new AssociatedFigure(droneModel, null, new Figure(), 0)
        );

        assertTrue(exception.getMessage().contains("Invalid drone model or type"));
    }

    @Test
    void ensureBothNullParametersThrowIllegalArgumentException() {
        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new AssociatedFigure(null, null, new Figure(), 0)
        );

        assertTrue(exception.getMessage().contains("Invalid drone model or type"));
    }

    @Test
    void ensureEmptyTypeIsAccepted() {
        // Arrange
        String emptyType = "";

        // Act
        AssociatedFigure associatedFigure = new AssociatedFigure(droneModel, emptyType, new Figure(), 0);

        // Assert
        assertEquals(droneModel, associatedFigure.getDroneModel());
        assertEquals(emptyType, associatedFigure.getType());
    }

    @Test
    void ensureDifferentTypeValuesAreAccepted() {
        // Arrange
        String[] types = {"LED", "Camera", "Speaker", "Sensor", "Light Strip"};

        // Act & Assert
        for (String type : types) {
            AssociatedFigure associatedFigure = new AssociatedFigure(droneModel, type, new Figure(), 0);
            assertEquals(droneModel, associatedFigure.getDroneModel());
            assertEquals(type, associatedFigure.getType());
        }
    }

    @Test
    void ensureTwoDroneTypeModelsWithSameDataAreEqual() {
        // Arrange
        Figure figure = new Figure();
        AssociatedFigure associatedFigure1 = new AssociatedFigure(droneModel, validType, figure, 0);
        AssociatedFigure associatedFigure2 = new AssociatedFigure(droneModel, validType, figure, 0);

        // Act & Assert
        assertEquals(associatedFigure1, associatedFigure2);
        assertEquals(associatedFigure1.hashCode(), associatedFigure2.hashCode());
    }

    @Test
    void ensureDroneTypeModelIsEqualToItself() {
        // Arrange
        AssociatedFigure associatedFigure = new AssociatedFigure(droneModel, validType, new Figure(), 0);

        // Act & Assert
        assertEquals(associatedFigure, associatedFigure);
    }

    @Test
    void ensureDroneTypeModelIsNotEqualToNull() {
        // Arrange
        AssociatedFigure associatedFigure = new AssociatedFigure(droneModel, validType, new Figure(), 0);

        // Act & Assert
        assertNotEquals(associatedFigure, null);
    }

    @Test
    void ensureDroneTypeModelIsNotEqualToDifferentClass() {
        // Arrange
        AssociatedFigure associatedFigure = new AssociatedFigure(droneModel, validType, new Figure(), 0);
        String otherObject = "Not a DroneTypeModel";

        // Act & Assert
        assertNotEquals(associatedFigure, otherObject);
    }

    @Test
    void ensureDroneTypeModelsWithDifferentTypesAreNotEqual() {
        // Arrange
        AssociatedFigure associatedFigure1 = new AssociatedFigure(droneModel, "LED", new Figure(), 0);
        AssociatedFigure associatedFigure2 = new AssociatedFigure(droneModel, "Camera", new Figure(), 0);

        // Act & Assert
        assertNotEquals(associatedFigure1, associatedFigure2);
        assertNotEquals(associatedFigure1.hashCode(), associatedFigure2.hashCode());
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

        AssociatedFigure associatedFigure1 = new AssociatedFigure(droneModel, "LED", new Figure(), 0);
        AssociatedFigure associatedFigure2 = new AssociatedFigure(differentDroneModel, "Camera", new Figure(), 0);

        // Act & Assert
        assertNotEquals(associatedFigure1, associatedFigure2);
        assertNotEquals(associatedFigure1.hashCode(), associatedFigure2.hashCode());
    }

    @Test
    void ensureHashCodeConsistency() {
        // Arrange
        AssociatedFigure associatedFigure = new AssociatedFigure(droneModel, validType, new Figure(), 0);

        // Act
        int hashCode1 = associatedFigure.hashCode();
        int hashCode2 = associatedFigure.hashCode();

        // Assert
        assertEquals(hashCode1, hashCode2);
    }
}