package domain.showProposal;

import domain.catalogue.Figure;
import domain.droneLanguage.DroneLanguage;
import domain.droneModel.*;
import domain.valueObjects.Description;
import domain.valueObjects.G4File;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import services.plugins.model.Plugin;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AssociatedFigureTest {

    private DroneModel droneModel;
    private String validType;
    private Figure validFigure;

    @BeforeEach
    void setUp() {
        // Create a sample DroneModel for testing
        ModelName modelName = new ModelName("DJI Mini");
        Description droneDescription = new Description("Compact drone");
        List<WindToleranceLevel> windToleranceLevels = new ArrayList<>();
        windToleranceLevels.add(new WindToleranceLevel(249.0, 40.9));
        WindTolerance windTolerance = new WindTolerance(windToleranceLevels);
        DroneType droneType = new DroneType("name", "dec");
        DroneLanguage droneLanguage = new DroneLanguage("name", "3.4",  new Plugin());

        droneModel = new DroneModel(modelName, droneDescription, windTolerance, droneType, droneLanguage);
        validType = "LED";
        validFigure = new Figure();
    }

    @Test
    void ensureValidDroneTypeModelIsCreatedSuccessfully() {
        // Act
        AssociatedFigure associatedFigure = new AssociatedFigure(droneModel, validType, validFigure, 0);

        // Assert
        assertEquals(droneModel, associatedFigure.getDroneModel());
        assertEquals(validType, associatedFigure.getType());
        assertEquals(validFigure, associatedFigure.getFigure());
        assertEquals(0, associatedFigure.getIndexPosition());
    }

    @Test
    void ensureNullDroneModelThrowsIllegalArgumentException() {
        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new AssociatedFigure(null, validType, validFigure, 0)
        );

        assertTrue(exception.getMessage().contains("Invalid drone model or type"));
    }

    @Test
    void ensureNullTypeThrowsIllegalArgumentException() {
        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new AssociatedFigure(droneModel, null, validFigure, 0)
        );

        assertTrue(exception.getMessage().contains("Invalid drone model or type"));
    }

    @Test
    void ensureBothNullParametersThrowIllegalArgumentException() {
        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new AssociatedFigure(null, null, validFigure, 0)
        );

        assertTrue(exception.getMessage().contains("Invalid drone model or type"));
    }

    @Test
    void ensureNullFigureThrowsIllegalArgumentException() {
        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new AssociatedFigure(droneModel, validType, null, 0)
        );

        assertTrue(exception.getMessage().contains("Invalid figure"));
    }

    @Test
    void ensureNegativeIndexPositionThrowsIllegalArgumentException() {
        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new AssociatedFigure(droneModel, validType, validFigure, -1)
        );

        assertTrue(exception.getMessage().contains("Invalid index position"));
    }

    @Test
    void ensureNegativeIndexPositionWithMultipleNegativeValuesThrowsIllegalArgumentException() {
        // Arrange
        int[] negativeValues = {-1, -5, -10, -100, Integer.MIN_VALUE};

        // Act & Assert
        for (int negativeIndex : negativeValues) {
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> new AssociatedFigure(droneModel, validType, validFigure, negativeIndex)
            );
            assertTrue(exception.getMessage().contains("Invalid index position"));
        }
    }

    @Test
    void ensureZeroIndexPositionIsValid() {
        // Act
        AssociatedFigure associatedFigure = new AssociatedFigure(droneModel, validType, validFigure, 0);

        // Assert
        assertEquals(0, associatedFigure.getIndexPosition());
    }

    @Test
    void ensurePositiveIndexPositionsAreValid() {
        // Arrange
        int[] positiveValues = {1, 5, 10, 100, 1000, Integer.MAX_VALUE};

        // Act & Assert
        for (int positiveIndex : positiveValues) {
            AssociatedFigure associatedFigure = new AssociatedFigure(droneModel, validType, validFigure, positiveIndex);
            assertEquals(positiveIndex, associatedFigure.getIndexPosition());
        }
    }

    @Test
    void ensureEmptyTypeIsAccepted() {
        // Arrange
        String emptyType = "";

        // Act
        AssociatedFigure associatedFigure = new AssociatedFigure(droneModel, emptyType, validFigure, 0);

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
            AssociatedFigure associatedFigure = new AssociatedFigure(droneModel, type, validFigure, 0);
            assertEquals(droneModel, associatedFigure.getDroneModel());
            assertEquals(type, associatedFigure.getType());
        }
    }

    @Test
    void ensureSpecialCharactersInTypeAreAccepted() {
        // Arrange
        String[] specialTypes = {"LED-Advanced", "Camera_HD", "Speaker@Max", "Sensor#1", "Light Strip (RGB)"};

        // Act & Assert
        for (String type : specialTypes) {
            AssociatedFigure associatedFigure = new AssociatedFigure(droneModel, type, validFigure, 0);
            assertEquals(type, associatedFigure.getType());
        }
    }

    @Test
    void ensureVeryLongTypeStringIsAccepted() {
        // Arrange
        String longType = "This is a very long type string that might be used to describe a complex drone component with many characteristics and specifications";

        // Act
        AssociatedFigure associatedFigure = new AssociatedFigure(droneModel, longType, validFigure, 0);

        // Assert
        assertEquals(longType, associatedFigure.getType());
    }

    @Test
    void ensureTwoDroneTypeModelsWithSameDataAreEqual() {
        // Arrange
        AssociatedFigure associatedFigure1 = new AssociatedFigure(droneModel, validType, validFigure, 0);
        AssociatedFigure associatedFigure2 = new AssociatedFigure(droneModel, validType, validFigure, 0);

        // Act & Assert
        assertEquals(associatedFigure1, associatedFigure2);
        assertEquals(associatedFigure1.hashCode(), associatedFigure2.hashCode());
    }

    @Test
    void ensureDroneTypeModelIsEqualToItself() {
        // Arrange
        AssociatedFigure associatedFigure = new AssociatedFigure(droneModel, validType, validFigure, 0);

        // Act & Assert
        assertEquals(associatedFigure, associatedFigure);
    }

    @Test
    void ensureDroneTypeModelIsNotEqualToNull() {
        // Arrange
        AssociatedFigure associatedFigure = new AssociatedFigure(droneModel, validType, validFigure, 0);

        // Act & Assert
        assertNotEquals(associatedFigure, null);
    }

    @Test
    void ensureDroneTypeModelIsNotEqualToDifferentClass() {
        // Arrange
        AssociatedFigure associatedFigure = new AssociatedFigure(droneModel, validType, validFigure, 0);
        String otherObject = "Not a DroneTypeModel";

        // Act & Assert
        assertNotEquals(associatedFigure, otherObject);
    }

    @Test
    void ensureDroneTypeModelsWithDifferentTypesAreNotEqual() {
        // Arrange
        AssociatedFigure associatedFigure1 = new AssociatedFigure(droneModel, "LED", validFigure, 0);
        AssociatedFigure associatedFigure2 = new AssociatedFigure(droneModel, "Camera", validFigure, 0);

        // Act & Assert
        assertNotEquals(associatedFigure1, associatedFigure2);
        assertNotEquals(associatedFigure1.hashCode(), associatedFigure2.hashCode());
    }

    @Test
    void ensureDroneTypeModelsWithDifferentFiguresAreNotEqual() {
        // Arrange
        Figure differentFigure = new Figure();
        AssociatedFigure associatedFigure1 = new AssociatedFigure(droneModel, validType, validFigure, 0);
        AssociatedFigure associatedFigure2 = new AssociatedFigure(droneModel, validType, differentFigure, 0);

        // Act & Assert
        assertNotEquals(associatedFigure1, associatedFigure2);
        assertNotEquals(associatedFigure1.hashCode(), associatedFigure2.hashCode());
    }

    @Test
    void ensureDroneTypeModelsWithDifferentIndexPositionsAreNotEqual() {
        // Arrange
        AssociatedFigure associatedFigure1 = new AssociatedFigure(droneModel, validType, validFigure, 0);
        AssociatedFigure associatedFigure2 = new AssociatedFigure(droneModel, validType, validFigure, 1);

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
        DroneLanguage differentDroneLanguage = new DroneLanguage("eurgoug4", "3.4",  new Plugin());

        DroneModel differentDroneModel = new DroneModel(differentModelName, differentDescription,
                differentWindTolerance, differentDroneType, differentDroneLanguage);

        AssociatedFigure associatedFigure1 = new AssociatedFigure(droneModel, "LED", validFigure, 0);
        AssociatedFigure associatedFigure2 = new AssociatedFigure(differentDroneModel, "Camera", validFigure, 0);

        // Act & Assert
        assertNotEquals(associatedFigure1, associatedFigure2);
        assertNotEquals(associatedFigure1.hashCode(), associatedFigure2.hashCode());
    }

    @Test
    void ensureAllFieldsDifferentResultsInNotEqual() {
        // Arrange
        ModelName differentModelName = new ModelName("DJI Phantom");
        Description differentDescription = new Description("Heavy duty drone");
        List<WindToleranceLevel> windToleranceLevels = new ArrayList<>();
        windToleranceLevels.add(new WindToleranceLevel(300.0, 50.0));
        WindTolerance differentWindTolerance = new WindTolerance(windToleranceLevels);
        DroneType differentDroneType = new DroneType("nameergsdf", "dec");
        DroneLanguage differentDroneLanguage = new DroneLanguage("eurgoug4", "3.4",  new Plugin());

        DroneModel differentDroneModel = new DroneModel(differentModelName, differentDescription,
                differentWindTolerance, differentDroneType, differentDroneLanguage);
        Figure differentFigure = new Figure();

        AssociatedFigure associatedFigure1 = new AssociatedFigure(droneModel, "LED", validFigure, 0);
        AssociatedFigure associatedFigure2 = new AssociatedFigure(differentDroneModel, "Camera", differentFigure, 5);

        // Act & Assert
        assertNotEquals(associatedFigure1, associatedFigure2);
        assertNotEquals(associatedFigure1.hashCode(), associatedFigure2.hashCode());
    }

    @Test
    void ensureHashCodeConsistency() {
        // Arrange
        AssociatedFigure associatedFigure = new AssociatedFigure(droneModel, validType, validFigure, 0);

        // Act
        int hashCode1 = associatedFigure.hashCode();
        int hashCode2 = associatedFigure.hashCode();

        // Assert
        assertEquals(hashCode1, hashCode2);
    }

    @Test
    void ensureGettersReturnCorrectValues() {
        // Arrange
        int expectedIndex = 42;
        String expectedType = "Special Type";

        // Act
        AssociatedFigure associatedFigure = new AssociatedFigure(droneModel, expectedType, validFigure, expectedIndex);

        // Assert
        assertEquals(droneModel, associatedFigure.getDroneModel());
        assertEquals(expectedType, associatedFigure.getType());
        assertEquals(validFigure, associatedFigure.getFigure());
        assertEquals(expectedIndex, associatedFigure.getIndexPosition());
    }

    @Test
    void ensureDefaultConstructorCreatesValidObject() {
        // Act
        AssociatedFigure associatedFigure = new AssociatedFigure();

        // Assert
        assertNotNull(associatedFigure);
        assertNull(associatedFigure.getDroneModel());
        assertNull(associatedFigure.getType());
        assertNull(associatedFigure.getFigure());
        assertEquals(0, associatedFigure.getIndexPosition());
    }

    @Test
    void ensureMaxIntegerIndexPositionIsHandled() {
        // Act
        AssociatedFigure associatedFigure = new AssociatedFigure(droneModel, validType, validFigure, Integer.MAX_VALUE);

        // Assert
        assertEquals(Integer.MAX_VALUE, associatedFigure.getIndexPosition());
    }

    @Test
    void ensureMultipleAssociatedFiguresWithSequentialIndexesAreCreatedCorrectly() {
        // Arrange
        int numberOfFigures = 5;
        AssociatedFigure[] figures = new AssociatedFigure[numberOfFigures];

        // Act
        for (int i = 0; i < numberOfFigures; i++) {
            figures[i] = new AssociatedFigure(droneModel, "Type" + i, validFigure, i);
        }

        // Assert
        for (int i = 0; i < numberOfFigures; i++) {
            assertEquals(i, figures[i].getIndexPosition());
            assertEquals("Type" + i, figures[i].getType());
            assertEquals(droneModel, figures[i].getDroneModel());
            assertEquals(validFigure, figures[i].getFigure());
        }
    }

    @Test
    void ensureEqualsIsSymmetric() {
        // Arrange
        AssociatedFigure associatedFigure1 = new AssociatedFigure(droneModel, validType, validFigure, 0);
        AssociatedFigure associatedFigure2 = new AssociatedFigure(droneModel, validType, validFigure, 0);

        // Act & Assert
        assertEquals(associatedFigure1.equals(associatedFigure2), associatedFigure2.equals(associatedFigure1));
    }

    @Test
    void ensureEqualsIsTransitive() {
        // Arrange
        AssociatedFigure associatedFigure1 = new AssociatedFigure(droneModel, validType, validFigure, 0);
        AssociatedFigure associatedFigure2 = new AssociatedFigure(droneModel, validType, validFigure, 0);
        AssociatedFigure associatedFigure3 = new AssociatedFigure(droneModel, validType, validFigure, 0);

        // Act & Assert
        assertTrue(associatedFigure1.equals(associatedFigure2));
        assertTrue(associatedFigure2.equals(associatedFigure3));
        assertTrue(associatedFigure1.equals(associatedFigure3));
    }

    @Test
    void ensureHashCodeIsConsistentWithEquals() {
        // Arrange
        AssociatedFigure associatedFigure1 = new AssociatedFigure(droneModel, validType, validFigure, 0);
        AssociatedFigure associatedFigure2 = new AssociatedFigure(droneModel, validType, validFigure, 0);

        // Act & Assert
        if (associatedFigure1.equals(associatedFigure2)) {
            assertEquals(associatedFigure1.hashCode(), associatedFigure2.hashCode());
        }
    }
}