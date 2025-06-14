package domain.valueObjects;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DSLVersionTest {

    @Test
    void ensureConstructorStoresVersionCorrectly() {
        // Arrange & Act
        DSLVersion version = new DSLVersion("DSL version 1.2.3;");

        // Assert
        assertEquals("DSL version 1.2.3;", version.getVersion());
    }

    @Test
    void ensureConstructorThrowsForNull() {
        // Arrange, Act & Assert
        assertThrows(IllegalArgumentException.class, () -> new DSLVersion(null));
    }

    @Test
    void ensureConstructorThrowsForBlank() {
        // Arrange, Act & Assert
        assertThrows(IllegalArgumentException.class, () -> new DSLVersion(""));
        assertThrows(IllegalArgumentException.class, () -> new DSLVersion("   "));
    }

    @Test
    void ensureEqualsReturnsTrueForEqualObjects() {
        // Arrange
        DSLVersion v1 = new DSLVersion("DSL version 2.0.0;");
        DSLVersion v2 = new DSLVersion("DSL version 2.0.0;");

        // Act & Assert
        assertEquals(v1, v2);
    }

    @Test
    void ensureEqualsReturnsFalseForDifferentObjects() {
        // Arrange
        DSLVersion v1 = new DSLVersion("DSL version 2.0.0;");
        DSLVersion v2 = new DSLVersion("DSL version 3.0.0;");

        // Act & Assert
        assertNotEquals(v1, v2);
    }

    @Test
    void ensureHashCodeIsConsistentForEqualObjects() {
        // Arrange
        DSLVersion v1 = new DSLVersion("DSL version 2.0.0;");
        DSLVersion v2 = new DSLVersion("DSL version 2.0.0;");

        // Act & Assert
        assertEquals(v1.hashCode(), v2.hashCode());
    }

    @Test
    void ensureToStringReturnsVersion() {
        // Arrange
        DSLVersion v = new DSLVersion("DSL version 5.0.0;");

        // Act & Assert
        assertEquals("DSL version 5.0.0;", v.toString());
    }
}