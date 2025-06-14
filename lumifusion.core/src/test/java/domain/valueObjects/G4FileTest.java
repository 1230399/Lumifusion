package domain.valueObjects;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class G4FileTest {

    @Test
    void ensureGetGrammarNameReturnsCorrectValue() {
        // Arrange
        G4File g4File = new G4File("DroneJS", "grammar DroneJS;");

        // Act
        String name = g4File.getGrammarName();

        // Assert
        assertEquals("DroneJS", name);
    }

    @Test
    void ensureGetCodeReturnsCorrectValue() {
        // Arrange
        String code = "grammar DroneJS;";
        G4File g4File = new G4File("DroneJS", code);

        // Act
        String result = g4File.getCode();

        // Assert
        assertEquals(code, result);
    }

    @Test
    void ensureEqualsReturnsTrueForEqualObjects() {
        // Arrange
        G4File file1 = new G4File("A", "code");
        G4File file2 = new G4File("A", "code");

        // Act & Assert
        assertEquals(file1, file2);
    }

    @Test
    void ensureEqualsReturnsFalseForDifferentObjects() {
        // Arrange
        G4File file1 = new G4File("A", "code1");
        G4File file2 = new G4File("A", "code2");

        // Act & Assert
        assertNotEquals(file1, file2);
    }

    @Test
    void ensureHashCodeIsConsistentForEqualObjects() {
        // Arrange
        G4File file1 = new G4File("A", "code");
        G4File file2 = new G4File("A", "code");

        // Act & Assert
        assertEquals(file1.hashCode(), file2.hashCode());
    }

    @Test
    void ensureToStringContainsGrammarName() {
        // Arrange
        G4File g4File = new G4File("GrammarX", "grammar GrammarX;");

        // Act
        String result = g4File.toString();

        // Assert
        assertTrue(result.contains("GrammarX"));
    }

    @Test
    void ensureConstructorThrowsForBlankGrammarName() {
        // Arrange, Act & Assert
        assertThrows(IllegalArgumentException.class, () -> new G4File("", "grammar;"));
        assertThrows(IllegalArgumentException.class, () -> new G4File("   ", "grammar;"));
        assertThrows(IllegalArgumentException.class, () -> new G4File(null, "grammar;"));
    }

    @Test
    void ensureConstructorThrowsForBlankCode() {
        // Arrange, Act & Assert
        assertThrows(IllegalArgumentException.class, () -> new G4File("Grammar", ""));
        assertThrows(IllegalArgumentException.class, () -> new G4File("Grammar", "   "));
        assertThrows(IllegalArgumentException.class, () -> new G4File("Grammar", null));
    }
}