package domain.proposalTemplate;

import domain.plugin.Plugin;
import domain.plugin.PluginType;
import domain.valueObjects.G4File;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class DocumentTest {

    @Test
    void ensureGetIdReturnsNullForNewDocument() {
        // Arrange
        Document document = new Document();

        // Act
        Long id = document.getId();

        // Assert
        assertNull(id);
    }

    @Test
    void ensureGetNameReturnsCorrectValue() {
        // Arrange
        Document document = new Document("Premium", "content", "desc", "EN", null);

        // Act
        String name = document.getName();

        // Assert
        assertEquals("Premium", name);
    }

    @Test
    void ensureGetContentReturnsCorrectValue() {
        // Arrange
        Document document = new Document("Standard", "my template content", "desc", "PT", null);

        // Act
        String content = document.getContent();

        // Assert
        assertEquals("my template content", content);
    }

    @Test
    void ensureGetDescriptionReturnsCorrectValue() {
        // Arrange
        Document document = new Document("Standard", "c", "Corporate template", "EN", null);

        // Act
        String description = document.getDescription();

        // Assert
        assertEquals("Corporate template", description);
    }

    @Test
    void ensureGetLanguageReturnsCorrectValue() {
        // Arrange
        Document document = new Document("Standard", "c", "desc", "PT", null);

        // Act
        String language = document.getLanguage();

        // Assert
        assertEquals("PT", language);
    }

    @Test
    void ensureGetPluginCodeReturnsCorrectPlugin() {
        // Arrange
        Plugin plugin = new Plugin(PluginType.DRONE_LANGUAGE, new G4File("Grammar", "grammar Grammar;"));
        Document document = new Document("Standard", "c", "desc", "PT", plugin);

        // Act
        Plugin result = document.getPluginCode();

        // Assert
        assertEquals(plugin, result);
    }

    @Test
    void ensureGetCreatedAtReturnsInitializationTime() {
        // Arrange
        Document document = new Document("Standard", "c", "desc", "PT", null);

        // Act
        LocalDateTime createdAt = document.getCreatedAt();

        // Assert
        assertNotNull(createdAt);
        // Should be "now" or very recent
        assertTrue(createdAt.isBefore(LocalDateTime.now().plusSeconds(2)));
    }

    @Test
    void ensureDefaultConstructorInitializesCreatedAt() {
        // Arrange
        Document document = new Document();

        // Act
        LocalDateTime createdAt = document.getCreatedAt();

        // Assert
        assertNotNull(createdAt);
    }

    @Test
    void ensureParameterizedConstructorSetsAllFieldsCorrectly() {
        // Arrange
        String name = "Custom";
        String content = "Body";
        String description = "Some description";
        String language = "EN";
        Plugin plugin = new Plugin(PluginType.DRONE_LANGUAGE, new G4File("Grammar", "grammar Grammar;"));

        // Act
        Document document = new Document(name, content, description, language, plugin);

        // Assert
        assertEquals(name, document.getName());
        assertEquals(content, document.getContent());
        assertEquals(description, document.getDescription());
        assertEquals(language, document.getLanguage());
        assertEquals(plugin, document.getPluginCode());
        assertNotNull(document.getCreatedAt());
    }
}