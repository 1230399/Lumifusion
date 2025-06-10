package domain.showRequest;

import org.junit.jupiter.api.Test;
import utils.MecanograficCodeGenerator;

import static org.junit.jupiter.api.Assertions.*;

class ShowRequestIdentifierTest {

    @Test
    void ensureValidIdentifierIsAccepted() {
        // Arrange
        String validId = "SR:001/2024";

        // Act
        ShowRequestIdentifier identifier = new ShowRequestIdentifier(validId);

        // Assert
        assertEquals(validId, identifier.getId());
    }

    @Test
    void ensureIdentifierWithSpacesThrowsIllegalArgumentException() {
        // Arrange
        String invalidId = "SR: 001/2024";

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new ShowRequestIdentifier(invalidId)
        );

        assertTrue(exception.getMessage().contains("Show request identifier cannot contain spaces"));
        assertTrue(exception.getMessage().contains(invalidId));
    }

    @Test
    void ensureIdentifierWithMultipleSpacesThrowsIllegalArgumentException() {
        // Arrange
        String invalidId = "SR:  001 / 2024";

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new ShowRequestIdentifier(invalidId)
        );

        assertTrue(exception.getMessage().contains("Show request identifier cannot contain spaces"));
    }

    @Test
    void ensureIdentifierWithLeadingSpaceThrowsIllegalArgumentException() {
        // Arrange
        String invalidId = " SR:001/2024";

        // Act & Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> new ShowRequestIdentifier(invalidId)
        );
    }

    @Test
    void ensureIdentifierWithTrailingSpaceThrowsIllegalArgumentException() {
        // Arrange
        String invalidId = "SR:001/2024 ";

        // Act & Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> new ShowRequestIdentifier(invalidId)
        );
    }

    @Test
    void ensureNullIdentifierIsAccepted() {
        // Act
        ShowRequestIdentifier identifier = new ShowRequestIdentifier(null);

        // Assert
        assertNull(identifier.getId());
    }

    @Test
    void ensureEmptyIdentifierIsAccepted() {
        // Arrange
        String emptyId = "";

        // Act
        ShowRequestIdentifier identifier = new ShowRequestIdentifier(emptyId);

        // Assert
        assertEquals(emptyId, identifier.getId());
    }

    @Test
    void ensureIdentifierWithSpecialCharactersIsAccepted() {
        // Arrange
        String specialId = "SR:001/2024-A_B@C#D";

        // Act
        ShowRequestIdentifier identifier = new ShowRequestIdentifier(specialId);

        // Assert
        assertEquals(specialId, identifier.getId());
    }

    @Test
    void ensureTwoIdentifiersWithSameIdAreEqual() {
        // Arrange
        String id = "SR:001/2024";
        ShowRequestIdentifier identifier1 = new ShowRequestIdentifier(id);
        ShowRequestIdentifier identifier2 = new ShowRequestIdentifier(id);

        // Act & Assert
        assertEquals(identifier1, identifier2);
        assertEquals(identifier1.hashCode(), identifier2.hashCode());
    }

    @Test
    void ensureTwoIdentifiersWithDifferentIdsAreNotEqual() {
        // Arrange
        ShowRequestIdentifier identifier1 = new ShowRequestIdentifier("SR:001/2024");
        ShowRequestIdentifier identifier2 = new ShowRequestIdentifier("SR:002/2024");

        // Act & Assert
        assertNotEquals(identifier1, identifier2);
    }

    @Test
    void ensureIdentifierIsNotEqualToNull() {
        // Arrange
        ShowRequestIdentifier identifier = new ShowRequestIdentifier("SR:001/2024");

        // Act & Assert
        assertNotEquals(identifier, null);
    }

    @Test
    void ensureIdentifierIsNotEqualToDifferentClass() {
        // Arrange
        ShowRequestIdentifier identifier = new ShowRequestIdentifier("SR:001/2024");
        String otherObject = "SR:001/2024";

        // Act & Assert
        assertNotEquals(identifier, otherObject);
    }

    @Test
    void ensureIdentifierIsEqualToItself() {
        // Arrange
        ShowRequestIdentifier identifier = new ShowRequestIdentifier("SR:001/2024");

        // Act & Assert
        assertEquals(identifier, identifier);
    }

    @Test
    void ensureToStringReturnsTheId() {
        // Arrange
        String id = "SR:001/2024";
        ShowRequestIdentifier identifier = new ShowRequestIdentifier(id);

        // Act & Assert
        assertEquals(id, identifier.toString());
    }

    @Test
    void ensureToStringWithNullIdReturnsNull() {
        // Arrange
        ShowRequestIdentifier identifier = new ShowRequestIdentifier(null);

        // Act & Assert
        assertNull(identifier.toString());
    }

    @Test
    void ensureGeneratedMecanograficCodeIsAcceptedAsValidIdentifier() {
        // Arrange
        String generatedCode = MecanograficCodeGenerator.generateUpcomingMecanograficCodeWithYear(1, 2024, "SR");

        // Act
        ShowRequestIdentifier identifier = new ShowRequestIdentifier(generatedCode);

        // Assert
        assertNotNull(identifier.getId());
        assertEquals(generatedCode, identifier.getId());
        assertFalse(identifier.getId().contains(" "), "Generated code should not contain spaces");
    }

    @Test
    void ensureMultipleGeneratedCodesCreateValidIdentifiers() {
        // Arrange & Act & Assert
        for (int i = 1; i <= 10; i++) {
            String generatedCode = MecanograficCodeGenerator.generateUpcomingMecanograficCodeWithYear(i, 2024, "SR");

            ShowRequestIdentifier identifier = new ShowRequestIdentifier(generatedCode);

            assertNotNull(identifier.getId());
            assertEquals(generatedCode, identifier.getId());
            assertFalse(identifier.getId().contains(" "),
                    "Generated code " + generatedCode + " should not contain spaces");
        }
    }

    @Test
    void ensureGeneratedCodeWithDifferentYearsCreatesValidIdentifiers() {
        // Arrange
        int[] years = {2023, 2024, 2025, 2026};

        // Act & Assert
        for (int year : years) {
            String generatedCode = MecanograficCodeGenerator.generateUpcomingMecanograficCodeWithYear(1, year, "SR");

            ShowRequestIdentifier identifier = new ShowRequestIdentifier(generatedCode);

            assertNotNull(identifier.getId());
            assertEquals(generatedCode, identifier.getId());
            assertFalse(identifier.getId().contains(" "),
                    "Generated code for year " + year + " should not contain spaces");
        }
    }

    @Test
    void ensureGeneratedCodeWithDifferentInitialCharactersCreatesValidIdentifiers() {
        // Arrange
        String[] initialCharacters = {"SR", "REQ", "SHOW", "A", "XY"};

        // Act & Assert
        for (String initChars : initialCharacters) {
            String generatedCode = MecanograficCodeGenerator.generateUpcomingMecanograficCodeWithYear(1, 2024, initChars);

            ShowRequestIdentifier identifier = new ShowRequestIdentifier(generatedCode);

            assertNotNull(identifier.getId());
            assertEquals(generatedCode, identifier.getId());
            assertFalse(identifier.getId().contains(" "),
                    "Generated code with initial chars '" + initChars + "' should not contain spaces");
        }
    }

    @Test
    void ensureGeneratedCodeWithHighSequenceNumberCreatesValidIdentifier() {
        // Arrange
        String generatedCode = MecanograficCodeGenerator.generateUpcomingMecanograficCodeWithYear(9999, 2024, "SR");

        // Act
        ShowRequestIdentifier identifier = new ShowRequestIdentifier(generatedCode);

        // Assert
        assertNotNull(identifier.getId());
        assertEquals(generatedCode, identifier.getId());
        assertFalse(identifier.getId().contains(" "), "Generated code with high sequence should not contain spaces");
    }

    @Test
    void ensureGeneratedCodesWithSameParametersCreateEqualIdentifiers() {
        // Arrange
        String generatedCode1 = MecanograficCodeGenerator.generateUpcomingMecanograficCodeWithYear(5, 2024, "SR");
        String generatedCode2 = MecanograficCodeGenerator.generateUpcomingMecanograficCodeWithYear(5, 2024, "SR");

        // Act
        ShowRequestIdentifier identifier1 = new ShowRequestIdentifier(generatedCode1);
        ShowRequestIdentifier identifier2 = new ShowRequestIdentifier(generatedCode2);

        // Assert
        assertEquals(generatedCode1, generatedCode2, "Same parameters should generate same code");
        assertEquals(identifier1, identifier2, "Identifiers with same generated code should be equal");
        assertEquals(identifier1.hashCode(), identifier2.hashCode());
    }

    @Test
    void ensureGeneratedCodesWithDifferentParametersCreateDifferentIdentifiers() {
        // Arrange
        String generatedCode1 = MecanograficCodeGenerator.generateUpcomingMecanograficCodeWithYear(1, 2024, "SR");
        String generatedCode2 = MecanograficCodeGenerator.generateUpcomingMecanograficCodeWithYear(2, 2024, "SR");

        // Act
        ShowRequestIdentifier identifier1 = new ShowRequestIdentifier(generatedCode1);
        ShowRequestIdentifier identifier2 = new ShowRequestIdentifier(generatedCode2);

        // Assert
        assertNotEquals(generatedCode1, generatedCode2, "Different parameters should generate different codes");
        assertNotEquals(identifier1, identifier2, "Identifiers with different generated codes should not be equal");
    }

    @Test
    void ensureGeneratedCodeValidatesCorrectFormat() {
        // Arrange
        String generatedCode = MecanograficCodeGenerator.generateUpcomingMecanograficCodeWithYear(1, 2024, "SR");

        // Act
        ShowRequestIdentifier identifier = new ShowRequestIdentifier(generatedCode);

        // Assert
        assertNotNull(identifier.getId());
        assertFalse(identifier.getId().isEmpty(), "Generated code should not be empty");
        assertTrue(identifier.getId().contains("SR"), "Generated code should contain initial characters");
        assertTrue(identifier.getId().contains("2024"), "Generated code should contain the year");
        assertFalse(identifier.getId().contains(" "), "Generated code should not contain spaces");
    }

    @Test
    void ensureGeneratedCodeWithZeroSequenceCreatesValidIdentifier() {
        // Arrange
        String generatedCode = MecanograficCodeGenerator.generateUpcomingMecanograficCodeWithYear(0, 2024, "SR");

        // Act
        ShowRequestIdentifier identifier = new ShowRequestIdentifier(generatedCode);

        // Assert
        assertNotNull(identifier.getId());
        assertEquals(generatedCode, identifier.getId());
        assertFalse(identifier.getId().contains(" "), "Generated code with zero sequence should not contain spaces");
    }

    @Test
    void ensureGeneratedCodeCanBeUsedInToString() {
        // Arrange
        String generatedCode = MecanograficCodeGenerator.generateUpcomingMecanograficCodeWithYear(1, 2024, "SR");
        ShowRequestIdentifier identifier = new ShowRequestIdentifier(generatedCode);

        // Act
        String toStringResult = identifier.toString();

        // Assert
        assertEquals(generatedCode, toStringResult);
        assertFalse(toStringResult.contains(" "), "toString result should not contain spaces");
    }
}