package domain.showRequest;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ShowRequestIdentifierTest {

    @Test
    void generateCustomIdentifier_formatCorrect() {
        ShowRequestIdentifier id = ShowRequestIdentifier.generateCustomIdentifier(7, 2024);
        assertEquals("SR: 007/2024", id.getId());
    }

    @Test
    void equalsAndHashCode() {
        ShowRequestIdentifier id1 = ShowRequestIdentifier.generateCustomIdentifier(1,2025);
        ShowRequestIdentifier id2 = ShowRequestIdentifier.generateCustomIdentifier(1,2025);
        ShowRequestIdentifier id3 = ShowRequestIdentifier.generateCustomIdentifier(2,2025);

        assertEquals(id1, id2);
        assertEquals(id1.hashCode(), id2.hashCode());
        assertNotEquals(id1, id3);
    }
}