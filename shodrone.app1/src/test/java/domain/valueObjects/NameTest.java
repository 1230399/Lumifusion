package domain.valueObjects;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

public class NameTest {

    @Test
    public void ensure_valid_name_is_created() {
        Name name = new Name("John", "Doe");
        assertEquals("John", name.getFirstName());
        assertEquals("Doe", name.getLastName());
    }

    @Test
    public void ensure_invalid_name_throws_exception() {
        assertThrows(IllegalArgumentException.class, () -> new Name("J", "Doe"));
        assertThrows(IllegalArgumentException.class, () -> new Name("John", ""));
        assertThrows(IllegalArgumentException.class, () -> new Name("John", "Do@e"));
    }

    @Test
    public void ensure_get_full_name_returns_concatenated_name() {
        Name name = new Name("Jane", "Doe");
        assertEquals("Jane Doe", name.getFullName());
    }

    @Test
    public void ensure_to_strings_concatenated_name() {
        Name name = new Name("John", "Doe");
        assertEquals("John Doe", name.toString());

    }

    @Test
    public void ensure_equals_compares_by_value() {
        Name name1 = new Name("John", "Doe");
        Name name2 = new Name("John", "Doe");
        assertEquals(name1, name2);
    }

    @Test
    public void ensure_hash_compares_by_name() {
        Name name1 = new Name("John", "Doe");
        Name name2 = new Name("John", "Doe");
        assertEquals(name1.hashCode(), name2.hashCode());
    }
}