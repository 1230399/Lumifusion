package domain.droneLanguage;

import domain.valueObjects.G4File;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DroneLanguageTest {

    @Test
    void ensure_CreatesValidDroneLanguage() {
        DroneLanguage language = new DroneLanguage("Java", "1.0", new G4File());
        assertEquals("Java", language.getLanguageName());
        assertEquals("1.0", language.getVersion());
    }

    @Test
    void ensure_ThrowsExceptionIfNameIsEmpty() {
        assertThrows(IllegalArgumentException.class, () -> new DroneLanguage("", "1.0", new G4File()));
    }

    @Test
    void ensure_ThrowsExceptionIfVersionIsEmpty() {
        assertThrows(IllegalArgumentException.class, () -> new DroneLanguage("Python", "", new G4File()));
    }

    @Test
    void ensure_EqualsIfSameLanguageAndVersion() {
        DroneLanguage lang1 = new DroneLanguage("Python", "3.9", new G4File());
        DroneLanguage lang2 = new DroneLanguage("Python", "3.9", new G4File());
        assertEquals(lang1, lang2);
    }

    @Test
    void ensure_HashCodeIsEqualForSameLanguageAndVersion() {
        DroneLanguage lang1 = new DroneLanguage("Python", "3.9", new G4File());
        DroneLanguage lang2 = new DroneLanguage("Python", "3.9", new G4File());
        assertEquals(lang1.hashCode(), lang2.hashCode());
    }

    @Test
    void ensure_NotEqualsIfDifferentLanguageOrVersion() {
        DroneLanguage lang1 = new DroneLanguage("Python", "3.9", new G4File());
        DroneLanguage lang2 = new DroneLanguage("Python", "3.8", new G4File());
        assertNotEquals(lang1, lang2);
    }
}
