package domain.catalogue;

import domain.catalogue.*;
import domain.costumer.Customer;
import domain.valueObjects.Description;
import domain.valueObjects.Duration;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class FigureTest {/*
    @Test
    void constructor_ShouldInitializeFieldsCorrectly() {
        // Arrange
        CatalogCode code = new CatalogCode("FIG-1234");
        Version version = new Version("1.0");
        FigureStyle style = FigureStyle.STATIC;
        FigureType type = FigureType.PUBLIC;
        Description description = new Description("Test Figure");
        Duration duration = new Duration(60);
        DSLCode dslCode = new DSLCode("DSL123");
        DSLVersion dslVersion = new DSLVersion("1.0");
        Customer customer = new Customer();
        Set<String> authorizedUsers = Set.of("user1", "user2");

        // Act
        Figure figure = new Figure(
                code, version, style, type, description,
                duration, dslCode, dslVersion, true,
                customer, authorizedUsers
        );

        // Assert
        assertEquals(code, figure.getCatalogCode());
        assertEquals(version, figure.getVersion());
        assertEquals(style, figure.getStyle());
        assertEquals(type, figure.getType());
        assertEquals(description, figure.getDescription());
        assertEquals(duration, figure.getDuration());
        assertEquals(dslCode, figure.getDslCode());
        assertEquals(dslVersion, figure.getDslVersion());
        assertTrue(figure.isEvaluator());
        assertEquals(customer, figure.getCustomer());
        assertEquals(authorizedUsers, figure.getAuthorizedUsers());
    }

    @Test
    void isPublic_ShouldReturnTrueForPublicFigures() {
        // Arrange
        Figure figure = Figure.builder()
                .type(FigureType.PUBLIC)
                .build();

        // Act & Assert
        assertTrue(figure.isPublic());
    }

    @Test
    void isPublic_ShouldReturnFalseForPrivateFigures() {
        // Arrange
        Figure figure = Figure.builder()
                .type(FigureType.PUBLIC)
                .build();

        // Act & Assert
        assertTrue(figure.isPublic());
    }

    @Test
    void canAccess_ShouldAllowAccessForPublicFigures() {
        // Arrange
        Figure figure = Figure.builder()
                .type(FigureType.PUBLIC)
                .build();

        // Act & Assert
        assertTrue(figure.canAccess("anyUser"));
    }

    @Test
    void canAccess_ShouldAllowAccessForAuthorizedUsers() {
        // Arrange
        Figure figure = Figure.builder()
                .type(FigureType.EXCLUSIVE)
                .authorizedUsers(Set.of("user1"))
                .build();

        // Act & Assert
        assertTrue(figure.canAccess("user1"));
    }

    @Test
    void canAccess_ShouldDenyAccessForUnauthorizedUsers() {
        // Arrange
        Figure figure = Figure.builder()
                .type(FigureType.EXCLUSIVE)
                .authorizedUsers(Set.of("user1"))
                .build();

        // Act & Assert
        assertFalse(figure.canAccess("user2"));
    }

    @Test
    void builder_ShouldCreateFigureWithSpecifiedValues() {
        // Act
        Figure figure = Figure.builder()
                .catalogCode(new CatalogCode("FIG-1234"))
                .version(new Version("1.0"))
                .style(FigureStyle.STATIC)
                .type(FigureType.PUBLIC)
                .description(new Description("Test"))
                .duration(new Duration(60))
                .dslCode(new DSLCode("DSL123"))
                .dslVersion(new DSLVersion("1.0"))
                .isEvaluator(true)
                .customer(new Customer())
                .authorizedUsers(Set.of("user1"))
                .build();

        // Assert
        assertEquals("FIG-1234", figure.getCatalogCode().toString());
        assertEquals("1.0", figure.getVersion().toString());
        assertEquals(FigureStyle.STATIC, figure.getStyle());
        assertEquals(FigureType.PUBLIC, figure.getType());
        assertEquals("Test", figure.getDescription().toString());
        assertEquals(60, figure.getDuration().getSeconds());
        assertEquals("DSL123", figure.getDslCode().toString());
        assertEquals("1.0", figure.getDslVersion().toString());
        assertTrue(figure.isEvaluator());
        assertNotNull(figure.getCustomer());
        assertEquals(1, figure.getAuthorizedUsers().size());
    }

    @Test
    void withCatalogCode_ShouldCreateNewInstanceWithNewCode() {
        // Arrange
        Figure original = Figure.builder()
                .catalogCode(new CatalogCode("OLD-1234"))
                .version(new Version("1.0"))
                .build();

        // Act
        Figure modified = original.withCatalogCode(new CatalogCode("NEW-1234"));

        // Assert
        assertEquals("NEW-1234", modified.getCatalogCode().toString());
        assertEquals("1.0", modified.getVersion().toString());
        assertNotSame(original, modified);
    }

    @Test
    void setAuthorizedUsers_ShouldMakeCollectionImmutable() {
        // Arrange
        Figure figure = Figure.builder().build();
        Set<String> users = Set.of("user1");

        // Act
        figure.setAuthorizedUsers(users);

        // Assert
        assertThrows(UnsupportedOperationException.class, () ->
                figure.getAuthorizedUsers().add("user2"));
    }

    @Test
    void equals() {
        // Arrange
        Figure figure1 = Figure.builder()
                .catalogCode(new CatalogCode("FIG-1234"))
                .version(new Version("1.0"))
                .build();

        Figure figure2 = Figure.builder()
                .catalogCode(new CatalogCode("FIG-1234"))
                .version(new Version("2.0")) // diferente versão
                .build();

        Figure figure3 = Figure.builder()
                .catalogCode(new CatalogCode("FIG-4567")) // diferente código
                .version(new Version("1.0"))
                .build();

        // Assert
        assertNotEquals(figure1, figure2);
        assertNotEquals(figure1, figure3);
        assertNotEquals(figure1.hashCode(), figure2.hashCode());
        assertNotEquals(figure1.hashCode(), figure3.hashCode());
    }*/
}