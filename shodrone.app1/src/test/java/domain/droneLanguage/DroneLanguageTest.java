package domain.droneLanguage;

import domain.droneModel.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
class DroneLanguageTest {

    @Test
    void ensure_CreatesValidDroneLanguage() {
        DroneLanguage language = new DroneLanguage("Java", "1.0");
        assertEquals("Java", language.getLanguageName());
        assertEquals("1.0", language.getVersion());
    }

    @Test
    void ensure_ThrowsExceptionIfNameIsEmpty() {
        assertThrows(IllegalArgumentException.class, () -> new DroneLanguage("", "1.0"));
    }

    @Test
    void ensure_ThrowsExceptionIfVersionIsEmpty() {
        assertThrows(IllegalArgumentException.class, () -> new DroneLanguage("Python", ""));
    }

    @Test
    void ensure_EqualsIfSameLanguageAndVersion() {
        DroneLanguage lang1 = new DroneLanguage("Python", "3.9");
        DroneLanguage lang2 = new DroneLanguage("Python", "3.9");
        assertEquals(lang1, lang2);
    }

    @Test
    void ensure_HashCodeIsEqualForSameLanguageAndVersion() {
        DroneLanguage lang1 = new DroneLanguage("Python", "3.9");
        DroneLanguage lang2 = new DroneLanguage("Python", "3.9");
        assertEquals(lang1.hashCode(), lang2.hashCode());
    }

    @Test
    void ensure_NotEqualsIfDifferentLanguageOrVersion() {
        DroneLanguage lang1 = new DroneLanguage("Python", "3.9");
        DroneLanguage lang2 = new DroneLanguage("Python", "3.8");
        assertNotEquals(lang1, lang2);
    }
}
