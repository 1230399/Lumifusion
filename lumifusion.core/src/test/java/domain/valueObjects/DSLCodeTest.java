package domain.valueObjects;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DSLCodeTest {

    @Test
    void ensureConstructorStoresCodeCorrectly() {
        // Arrange & Act
        DSLCode code = new DSLCode("Timeline { ... }");

        // Assert
        assertEquals("Timeline { ... }", code.getCode());
    }

    @Test
    void ensureConstructorThrowsForNull() {
        // Arrange, Act & Assert
        assertThrows(IllegalArgumentException.class, () -> new DSLCode(null));
    }

    @Test
    void ensureConstructorThrowsForBlank() {
        // Arrange, Act & Assert
        assertThrows(IllegalArgumentException.class, () -> new DSLCode(""));
        assertThrows(IllegalArgumentException.class, () -> new DSLCode("   "));
    }

    @Test
    void ensureEqualsReturnsTrueForEqualObjects() {
        // Arrange
        DSLCode a = new DSLCode("A");
        DSLCode b = new DSLCode("A");

        // Act & Assert
        assertEquals(a, b);
    }

    @Test
    void ensureEqualsReturnsFalseForDifferentObjects() {
        // Arrange
        DSLCode a = new DSLCode("A");
        DSLCode b = new DSLCode("B");

        // Act & Assert
        assertNotEquals(a, b);
    }

    @Test
    void ensureHashCodeIsConsistentForEqualObjects() {
        // Arrange
        DSLCode a = new DSLCode("X");
        DSLCode b = new DSLCode("X");

        // Act & Assert
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void ensureToStringReturnsCode() {
        // Arrange
        DSLCode code = new DSLCode("Timeline { ... }");

        // Act & Assert
        assertEquals("Timeline { ... }", code.toString());
    }
}