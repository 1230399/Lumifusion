package domain.representative;

import domain.representative.Position;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PositionTest {

    @Test
    void shouldCreateValidPosition() {
        Position pos = new Position("Manager");
        assertEquals("Manager", pos.getPosition());
    }

    @Test
    void shouldAllowPositionWithSpacesAndSymbols() {
        Position pos = new Position("Vice-President / HR");
        assertEquals("Vice-President / HR", pos.getPosition());
    }

    @Test
    void shouldFailWhenPositionIsNull() {
        assertThrows(IllegalArgumentException.class, () -> new Position(null));
    }

    @Test
    void shouldFailWhenPositionIsEmpty() {
        assertThrows(IllegalArgumentException.class, () -> new Position(""));
        assertThrows(IllegalArgumentException.class, () -> new Position(" "));
    }

    @Test
    void shouldFailWhenPositionTooShort() {
        assertThrows(IllegalArgumentException.class, () -> new Position("A"));
    }

    @Test
    void shouldFailWhenPositionTooLong() {
        String longStr = "A".repeat(51);
        assertThrows(IllegalArgumentException.class, () -> new Position(longStr));
    }

    @Test
    void shouldFailWhenInvalidCharactersUsed() {
        assertThrows(IllegalArgumentException.class, () -> new Position("Manager@"));
        assertThrows(IllegalArgumentException.class, () -> new Position("Lead#Dev"));
        assertThrows(IllegalArgumentException.class, () -> new Position("Director!"));
    }

    @Test
    void shouldAcceptAccentedCharacters() {
        Position pos = new Position("Diretor de Relações Públicas");
        assertEquals("Diretor de Relações Públicas", pos.getPosition());
    }

    @Test
    void shouldBeEqualWhenSamePosition() {
        Position p1 = new Position("CTO");
        Position p2 = new Position("CTO");
        assertEquals(p1, p2);
    }

    @Test
    void shouldNotBeEqualWhenDifferentPositions() {
        Position p1 = new Position("CTO");
        Position p2 = new Position("CEO");
        assertNotEquals(p1, p2);
    }

    @Test
    void toStringShouldReturnPosition() {
        Position pos = new Position("Engineer");
        assertEquals("Engineer", pos.toString());
    }
}
