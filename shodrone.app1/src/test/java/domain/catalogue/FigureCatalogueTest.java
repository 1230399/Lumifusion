package domain.catalogue;


import domain.figureCategory.Category;
import domain.figureCategory.Designation;
import domain.valueObjects.Description;
import domain.valueObjects.Duration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FigureCatalogueTest {

    private CatalogCode validCatalogCode;
    private Version validVersion;
    private FigureStyle validStyle;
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
        validStyle = FigureStyle.CLASSIC;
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
        Figure figure = new Figure(validCatalogCode, validVersion, validStyle, exclusiveType, validDescription, validDuration, validDslCode, validDslVersion, categories);

        assertEquals(exclusiveType, figure.getType());
        assertEquals(Status.ACTIVATED, figure.getStatus());
        assertEquals(validCatalogCode, figure.getCatalogCode());
        assertEquals(validVersion, figure.getVersion());
        assertEquals(validStyle, figure.getStyle());
        assertEquals(validDescription, figure.getDescription());
        assertEquals(validDuration, figure.getDuration());
        assertEquals(validDslCode, figure.getDslCode());
        assertEquals(validDslVersion, figure.getDslVersion());
        assertEquals(categories, figure.getCategory());
    }

    @Test
    void shouldCreateFigureWithPublicType() {
        Figure figure = new Figure(validCatalogCode, validVersion, validStyle, publicType, validDescription, validDuration, validDslCode, validDslVersion, categories);

        assertEquals(publicType, figure.getType());
        assertEquals(Status.ACTIVATED, figure.getStatus());
    }

    @Test
    void shouldThrowExceptionForInvalidFigureType() {
        // Criando um tipo inválido via mock ou null para simular o erro
        FigureType invalidType = null;

        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> {
            new Figure(validCatalogCode, validVersion, validStyle, invalidType, validDescription, validDuration, validDslCode, validDslVersion, categories);
        });

        assertEquals("Figure requires customer or type EXCLUSIVE", thrown.getMessage());
    }

    @Test
    void shouldDecommissionFigure() {
        Figure figure = new Figure(validCatalogCode, validVersion, validStyle, exclusiveType, validDescription, validDuration, validDslCode, validDslVersion, categories);
        assertEquals(Status.ACTIVATED, figure.getStatus());

        figure.decommissionFigure();
        assertEquals(Status.DEACTIVATED, figure.getStatus());
    }

    @Test
    void testSettersAndGetters() {
        Figure figure = new Figure(validCatalogCode, validVersion, validStyle, exclusiveType, validDescription, validDuration, validDslCode, validDslVersion, categories);

        CatalogCode newCatalogCode = new CatalogCode("FG-8765WXYZ");
        figure.setCatalogCode(newCatalogCode);
        assertEquals(newCatalogCode, figure.getCatalogCode());

        Version newVersion = new Version("v2.0");
        figure.setVersion(newVersion);
        assertEquals(newVersion, figure.getVersion());

        FigureStyle newStyle = FigureStyle.DYNAMIC;
        figure.setStyle(newStyle);
        assertEquals(newStyle, figure.getStyle());

        FigureType newType = FigureType.PUBLIC;
        figure.setType(newType);
        assertEquals(newType, figure.getType());

        Description newDescription = new Description("Nova descrição");
        figure.setDescription(newDescription);
        assertEquals(newDescription, figure.getDescription());

        Duration newDuration = new Duration(300);
        figure.setDuration(newDuration);
        assertEquals(newDuration, figure.getDuration());

        DSLCode newDslCode = new DSLCode("DSL-999");
        figure.setDslCode(newDslCode);
        assertEquals(newDslCode, figure.getDslCode());

        DSLVersion newDslVersion = new DSLVersion("2.0");
        figure.setDslVersion(newDslVersion);
        assertEquals(newDslVersion, figure.getDslVersion());

        List<Category> newCategories = Collections.singletonList(new Category(new Designation("New Category")));
        figure.setCategory(newCategories);
        assertEquals(newCategories, figure.getCategory());

        figure.setStatus(Status.DEACTIVATED);
        assertEquals(Status.DEACTIVATED, figure.getStatus());

        Long newInternID = 123L;
        figure.setInternID(newInternID);
        assertEquals(newInternID, figure.getInternID());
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
        assertEquals("Catalog code must follow the pattern XXX-1234", e.getMessage());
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
}

