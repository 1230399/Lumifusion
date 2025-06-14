package domain.valueObjects;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StringProposalTest {

    @Test
    void ensureConstructorStoresProposalCorrectly() {
        // Arrange & Act
        StringProposal proposal = new StringProposal("My Proposal");

        // Assert
        assertEquals("My Proposal", proposal.getContent());
    }

    @Test
    void ensureConstructorThrowsForNull() {
        // Arrange, Act & Assert
        assertThrows(IllegalArgumentException.class, () -> new StringProposal(null));
    }

    @Test
    void ensureConstructorThrowsForBlank() {
        // Arrange, Act & Assert
        assertThrows(IllegalArgumentException.class, () -> new StringProposal(""));
        assertThrows(IllegalArgumentException.class, () -> new StringProposal("   "));
    }

    @Test
    void ensureEqualsReturnsTrueForEqualObjects() {
        // Arrange
        StringProposal a = new StringProposal("abc");
        StringProposal b = new StringProposal("abc");

        // Act & Assert
        assertEquals(a, b);
    }

    @Test
    void ensureEqualsReturnsFalseForDifferentObjects() {
        // Arrange
        StringProposal a = new StringProposal("abc");
        StringProposal b = new StringProposal("def");

        // Act & Assert
        assertNotEquals(a, b);
    }

    @Test
    void ensureHashCodeIsConsistentForEqualObjects() {
        // Arrange
        StringProposal a = new StringProposal("Hello!");
        StringProposal b = new StringProposal("Hello!");

        // Act & Assert
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void ensureToStringReturnsProposal() {
        // Arrange
        StringProposal proposal = new StringProposal("abc xyz");

        // Act & Assert
        assertEquals("abc xyz", proposal.toString());
    }
}