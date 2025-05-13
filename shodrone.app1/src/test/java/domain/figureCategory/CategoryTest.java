package domain.figureCategory;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CategoryTest {

    @Test
    void testCategoryCreationSetsActiveStatus() {
        Designation designation = new Designation("Test Category");
        Category category = new Category(designation);

        assertEquals(designation, category.getDesignation());
        assertEquals(Status.ACTIVE, category.isActive());
    }

    @Test
    void testDisableCategoryChangesStatusToInactive() {
        Category category = new Category(new Designation("Some Category"));

        category.disableCategory();

        assertEquals(Status.INACTIVE, category.isActive());
    }

    @Test
    void testEnableCategoryChangesStatusToActive() {
        Category category = new Category(new Designation("Some Category"));
        category.disableCategory();

        category.enableCategory();

        assertEquals(Status.ACTIVE, category.isActive());
    }

    @Test
    void testSetDesignationUpdatesValue() {
        Category category = new Category(new Designation("Old"));
        Designation newDesignation = new Designation("New");

        category.setDesignation(newDesignation);

        assertEquals(newDesignation, category.getDesignation());
    }

    @Test
    void testToStringContainsDesignationAndStatus() {
        Designation designation = new Designation("Printable");
        Category category = new Category(designation);

        String expected = "Printable - [ACTIVE]";
        assertEquals(expected, category.toString());

        category.disableCategory();
        assertEquals("Printable - [INACTIVE]", category.toString());
    }

    @Test
    void testIdInitiallyNull() {
        Category category = new Category(new Designation("No ID yet"));
        assertNull(category.getId(), "ID should be null before persisting");
    }

    @Test
    void testNullDesignationThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> new Category(new Designation(null)));
    }

}
