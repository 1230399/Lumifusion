package domain.plugin;

import static org.junit.jupiter.api.Assertions.*;

import domain.valueObjects.G4File;
import org.junit.jupiter.api.Test;
import utils.NotificationService;

import static org.junit.jupiter.api.Assertions.*;

class PluginTest {

    private static final G4File VALID_G4_FILE = new G4File("TestGrammar", "grammar TestGrammar;");

    @Test
    void ensureGetMethodReturnsPluginType() {
        // Arrange
        Plugin plugin = new Plugin(PluginType.DRONE_LANGUAGE, VALID_G4_FILE);

        // Act
        PluginType method = plugin.getMethod();

        // Assert
        assertEquals(PluginType.DRONE_LANGUAGE, method);
    }

    @Test
    void ensureGetG4FileReturnsCorrectInstance() {
        // Arrange
        Plugin plugin = new Plugin(PluginType.DRONE_LANGUAGE, VALID_G4_FILE);

        // Act
        G4File g4File = plugin.getG4File();

        // Assert
        assertEquals(VALID_G4_FILE, g4File);
    }

    @Test
    void ensureGetIdReturnsNullForTransientPlugin() {
        // Arrange
        Plugin plugin = new Plugin(PluginType.DRONE_LANGUAGE, VALID_G4_FILE);

        // Act & Assert
        assertNull(plugin.getId());
    }

    @Test
    void ensureGetVersionReturnsNullIfNotSet() {
        // Arrange
        Plugin plugin = new Plugin(PluginType.DRONE_LANGUAGE, VALID_G4_FILE);

        // Act & Assert
        assertNull(plugin.getVersion());
    }

    @Test
    void ensureGetVersionReturnsCorrectValueWhenSet() {
        // Arrange
        String version = "1.0.1";
        Plugin plugin = new Plugin(PluginType.DRONE_LANGUAGE, VALID_G4_FILE, version);

        // Act
        String result = plugin.getVersion();

        // Assert
        assertEquals(version, result);
    }


}