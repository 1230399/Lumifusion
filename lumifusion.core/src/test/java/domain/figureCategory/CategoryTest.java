package domain.figureCategory;

import domain.valueObjects.Designation;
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
    void testChangeDesignationUpdatesValue() {
        Category category = new Category(new Designation("Old"));
        Designation newDesignation = new Designation("New");

        category.changeDesignation(newDesignation);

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

    @Test
    void testConstructorInitializesStatusCorrectly() {
        Category category = new Category(new Designation("Digital"));
        assertEquals(Status.ACTIVE, category.isActive(), "New categories should be ACTIVE by default");
    }

    @Test
    void testEnableCategoryIsIdempotent() {
        Category category = new Category(new Designation("Statue"));
        category.enableCategory(); // Already active
        assertEquals(Status.ACTIVE, category.isActive());
    }

    @Test
    void testDisableCategoryIsIdempotent() {
        Category category = new Category(new Designation("Action"));
        category.disableCategory();
        category.disableCategory(); // Already inactive
        assertEquals(Status.INACTIVE, category.isActive());
    }

    @Test
    void testChangingDesignationDoesNotAffectStatus() {
        Category category = new Category(new Designation("Original"));
        category.disableCategory();
        category.changeDesignation(new Designation("Updated"));
        assertEquals(Status.INACTIVE, category.isActive(), "Status should remain unchanged");
        assertEquals("Updated", category.getDesignation().getDesignation());
    }

    @Test
    void testToStringReflectsUpdatedDesignationAndStatus() {
        Category category = new Category(new Designation("Miniature"));
        category.changeDesignation(new Designation("Collectible"));
        category.disableCategory();
        String toString = category.toString();
        assertTrue(toString.contains("Collectible"));
        assertTrue(toString.contains("INACTIVE"));
    }

    @Test
    void testDesignationCannotBeNullInSetter() {
        Category category = new Category(new Designation("Test"));
        assertThrows(IllegalArgumentException.class, () -> category.changeDesignation(new Designation(null)));
    }

    @Test
    void testDesignationCannotBeEmptyString() {
        assertThrows(IllegalArgumentException.class, () -> new Category(new Designation("")));
    }

    @Test
    void testChangeDesignationWithSameValueStillWorks() {
        Designation d = new Designation("Same");
        Category category = new Category(d);
        category.changeDesignation(new Designation("Same"));
        assertEquals("Same", category.getDesignation().getDesignation());
    }
}
