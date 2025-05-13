package domain.catalogue;

import domain.costumer.*;
import domain.costumer.StatusCostumer;
import domain.costumer.TypeCostumer;
import domain.figureCategory.Category;
import domain.valueObjects.Description;
import domain.valueObjects.Duration;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FigureTest {

   /* private CatalogCode validCatalogCode = new CatalogCode("ABC-1234");
    private Version validVersion = new Version("1.0");
    private FigureStyle style = FigureStyle.DYNAMIC;
    private FigureType publicType = FigureType.PUBLIC;
    private FigureType exclusiveType = FigureType.EXCLUSIVE;
    private Description description = new Description("Test figure");
    private Duration duration = new Duration(10);
    private DSLCode dslCode = new DSLCode("DSL001");
    private DSLVersion dslVersion = new DSLVersion("v1.0");
    private List<Category> categories = List.of();
    private Customer customer = new Customer();

    @Test
    void createValidPublicFigureWithoutCustomer() {
        Figure figure = new Figure(
                validCatalogCode, validVersion, style, publicType,
                description, duration, dslCode, dslVersion, categories, null
        );

        assertNotNull(figure);
        assertEquals(Status.ACTIVATED, figure.getStatus());
        assertNull(figure.getCustomer());
    }

    @Test
    void createValidExclusiveFigureWithCustomer() {
        Figure figure = new Figure(
                validCatalogCode, validVersion, style, exclusiveType,
                description, duration, dslCode, dslVersion, categories, customer
        );

        assertNotNull(figure);
        assertEquals(Status.ACTIVATED, figure.getStatus());
        assertEquals(customer, figure.getCustomer());
    }

    @Test
    void shouldThrowWhenCreatingPublicFigureWithCustomer() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Figure(
                    validCatalogCode, validVersion, style, publicType,
                    description, duration, dslCode, dslVersion, categories, customer
            );
        });
    }

    @Test
    void shouldThrowWhenCreatingExclusiveFigureWithoutCustomer() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Figure(
                    validCatalogCode, validVersion, style, exclusiveType,
                    description, duration, dslCode, dslVersion, categories, null
            );
        });
    }

    @Test
    void decommissionFigureShouldChangeStatusToDeactivated() {
        Figure figure = new Figure(
                validCatalogCode, validVersion, style, exclusiveType,
                description, duration, dslCode, dslVersion, categories, customer
        );

        figure.decommissionFigure();

        assertEquals(Status.DEACTIVATED, figure.getStatus());
    }*/
}
