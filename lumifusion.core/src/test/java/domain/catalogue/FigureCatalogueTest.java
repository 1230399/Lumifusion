package domain.catalogue;


import domain.figureCategory.Category;
import domain.valueObjects.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FigureCatalogueTest {

    private CatalogCode validCatalogCode;
    private Version validVersion;
    private FigureType exclusiveType;
    private FigureType publicType;
    private Description validDescription;
    private Duration validDuration;
    private DSLCode validDslCode;
    private DSLVersion validDslVersion;
    private List<Category> categories;

    @BeforeEach
    void setUp() {
        validCatalogCode = new CatalogCode("FG-1234ABCD");
        validVersion = new Version("v1.0");
        exclusiveType = FigureType.EXCLUSIVE;
        publicType = FigureType.PUBLIC;
        validDescription = new Description("Descrição válida");
        validDuration = new Duration(120); // Exemplo: duração em segundos
        validDslCode = new DSLCode("DSL-001");
        validDslVersion = new DSLVersion("1.0");
        categories = Collections.emptyList(); // ou mock de Category se preferir
    }

    @Test
    void shouldCreateFigureWithExclusiveType() {
        Figure figure = new Figure(validCatalogCode, validVersion, exclusiveType, validDescription, validDuration, validDslCode, validDslVersion, categories);

        assertEquals(exclusiveType, figure.getType());
        assertEquals(Status.ACTIVATED, figure.getStatus());
        assertEquals(validCatalogCode, figure.getCatalogCode());
        assertEquals(validVersion, figure.getVersion());
        assertEquals(validDescription, figure.getDescription());
        assertEquals(validDuration, figure.getDuration());
        assertEquals(validDslCode, figure.getDslCode());
        assertEquals(validDslVersion, figure.getDslVersion());
        assertEquals(categories, figure.getCategory());
    }

    @Test
    void shouldCreateFigureWithPublicType() {
        Figure figure = new Figure(validCatalogCode, validVersion, publicType, validDescription, validDuration, validDslCode, validDslVersion, categories);

        assertEquals(publicType, figure.getType());
        assertEquals(Status.ACTIVATED, figure.getStatus());
    }

    @Test
    void shouldThrowExceptionForInvalidFigureType() {
        // Criando um tipo inválido via mock ou null para simular o erro
        FigureType invalidType = null;

        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> {
            new Figure(validCatalogCode, validVersion, invalidType, validDescription, validDuration, validDslCode, validDslVersion, categories);
        });

        assertEquals("Figure requires customer or type EXCLUSIVE", thrown.getMessage());
    }

    @Test
    void shouldDecommissionFigure() {
        Figure figure = new Figure(validCatalogCode, validVersion, exclusiveType, validDescription, validDuration, validDslCode, validDslVersion, categories);
        assertEquals(Status.ACTIVATED, figure.getStatus());

        figure.decommissionFigure();
        assertEquals(Status.DEACTIVATED, figure.getStatus());
    }

    // Testes para os Value Objects CatalogCode, DSLCode, Version com seus construtores e validações
    @Test
    void shouldCreateValidCatalogCode() {
        CatalogCode code = new CatalogCode("FG-ABCDEFGH");
        assertEquals("FG-ABCDEFGH", code.getCcode());
    }

    @Test
    void shouldThrowOnInvalidCatalogCode() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> {
            new CatalogCode("INVALID");
        });
        assertEquals("Catalog code must follow the pattern FG-12309874", e.getMessage());
    }

    @Test
    void shouldCreateValidDSLCode() {
        DSLCode code = new DSLCode("DSL-123");
        assertEquals("DSL-123", code.getCode());
    }

    @Test
    void shouldThrowOnInvalidDSLCode() {
        IllegalArgumentException e1 = assertThrows(IllegalArgumentException.class, () -> new DSLCode(null));
        assertEquals("DSL code cannot be null or empty", e1.getMessage());

        IllegalArgumentException e2 = assertThrows(IllegalArgumentException.class, () -> new DSLCode("  "));
        assertEquals("DSL code cannot be null or empty", e2.getMessage());
    }

    @Test
    void shouldCreateValidVersion() {
        Version version = new Version("v1.2");
        assertEquals("v1.2", version.getValueVersion());
    }

    @Test
    void shouldThrowOnInvalidVersion() {
        IllegalArgumentException e1 = assertThrows(IllegalArgumentException.class, () -> new Version(null));
        assertEquals("Version cannot be null or empty", e1.getMessage());

        IllegalArgumentException e2 = assertThrows(IllegalArgumentException.class, () -> new Version(""));
        assertEquals("Version cannot be null or empty", e2.getMessage());
    }

    // Test equals and hashCode on CatalogCode as example of value object testing
    @Test
    void testCatalogCodeEqualsAndHashCode() {
        CatalogCode c1 = new CatalogCode("FG-ABCDEFGH");
        CatalogCode c2 = new CatalogCode("FG-ABCDEFGH");
        CatalogCode c3 = new CatalogCode("FG-HGFEDCBA");

        assertEquals(c1, c2);
        assertNotEquals(c1, c3);
        assertEquals(c1.hashCode(), c2.hashCode());
        assertNotEquals(c1.hashCode(), c3.hashCode());
    }

    @Test
    void shouldActivateFigure() {
        Figure figure = new Figure(validCatalogCode, validVersion, exclusiveType, validDescription, validDuration, validDslCode, validDslVersion, categories);
        figure.activateFigure();
        assertEquals(Status.ACTIVATED, figure.getStatus());
    }

    @Test
    void shouldChangeVersion() {
        Figure figure = new Figure(validCatalogCode, validVersion, exclusiveType, validDescription, validDuration, validDslCode, validDslVersion, categories);
        Version newVersion = new Version("v2.0");
        figure.changeVersion(newVersion);
        assertEquals(newVersion, figure.getVersion());
    }

    @Test
    void shouldChangeType() {
        Figure figure = new Figure(validCatalogCode, validVersion, exclusiveType, validDescription, validDuration, validDslCode, validDslVersion, categories);
        FigureType newType = FigureType.EXCLUSIVE;
        figure.changeType(newType);
        assertEquals(newType, figure.getType());
    }

    @Test
    void shouldChangeDescription() {
        Figure figure = new Figure(validCatalogCode, validVersion, exclusiveType, validDescription, validDuration, validDslCode, validDslVersion, categories);
        Description newDescription = new Description("New description");
        figure.changeDescription(newDescription);
        assertEquals(newDescription, figure.getDescription());
    }

    @Test
    void shouldChangeDuration() {
        Figure figure = new Figure(validCatalogCode, validVersion, exclusiveType, validDescription, validDuration, validDslCode, validDslVersion, categories);
        Duration newDuration = new Duration(120);
        figure.changeDuration(newDuration);
        assertEquals(newDuration, figure.getDuration());
    }

    @Test
    void shouldChangeDSLCode() {
        Figure figure = new Figure(validCatalogCode, validVersion, exclusiveType, validDescription, validDuration, validDslCode, validDslVersion, categories);
        DSLCode newDSLCode = new DSLCode("DSL-456");
        figure.changeDSLCode(newDSLCode);
        assertEquals(newDSLCode, figure.getDslCode());
    }

    @Test
    void shouldChangeDSLVersion() {
        Figure figure = new Figure(validCatalogCode, validVersion, exclusiveType, validDescription, validDuration, validDslCode, validDslVersion, categories);
        DSLVersion newDSLVersion = new DSLVersion("2.0");
        figure.changeDSLVersion(newDSLVersion);
        assertEquals(newDSLVersion, figure.getDslVersion());
    }

    @Test
    void shouldChangeCategories() {
        Figure figure = new Figure(validCatalogCode, validVersion, exclusiveType, validDescription, validDuration, validDslCode, validDslVersion, categories);
        List<Category> newCategories = Arrays.asList(new Category(new Designation("Category")), new Category(new Designation("Category")));
        figure.changeCategories(newCategories);
        assertEquals(newCategories, figure.getCategory());
    }

    @Test
    void shouldGetAllProperties() {
        Figure figure = new Figure(validCatalogCode, validVersion, exclusiveType, validDescription, validDuration, validDslCode, validDslVersion, categories);

        assertNotNull(figure.getCatalogCode());
        assertNotNull(figure.getVersion());
        assertNotNull(figure.getType());
        assertNotNull(figure.getDescription());
        assertNotNull(figure.getDuration());
        assertNotNull(figure.getDslCode());
        assertNotNull(figure.getDslVersion());
        assertNotNull(figure.getCategory());
        assertNotNull(figure.getStatus());
    }

    @Test
    void shouldImplementEqualsCorrectly() {
        Version version1 = new Version("1.0");
        Version version2 = new Version("1.0");
        Version version3 = new Version("2.0");

        assertEquals(version1, version2);
        assertNotEquals(version1, version3);
        assertNotEquals(null, version1);
        assertNotEquals(new Object(), version1);
    }

    @Test
    void shouldImplementHashCodeCorrectly() {
        Version version1 = new Version("1.0");
        Version version2 = new Version("1.0");

        assertEquals(version1.hashCode(), version2.hashCode());
    }

    @Test
    void shouldImplementToStringCorrectly() {
        Version version = new Version("1.0");
        assertEquals("1.0", version.toString());
    }


}

