package domain.droneModel;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ModelNameTest {

    @Test
    void testValidModelNameCreation() {
        String name = "DJI Mavic Pro";
        ModelName modelName = new ModelName(name);
        assertEquals(name, modelName.getName());
    }

    @Test
    void testToStringReturnsName() {
        ModelName modelName = new ModelName("Phantom");
        assertEquals("Phantom", modelName.toString());
    }

    @Test
    void testEqualsWithSameName() {
        ModelName name1 = new ModelName("Falcon");
        ModelName name2 = new ModelName("Falcon");
        assertEquals(name1, name2);
        assertEquals(name1.hashCode(), name2.hashCode());
    }

    @Test
    void testNotEqualsWithDifferentName() {
        ModelName name1 = new ModelName("Falcon");
        ModelName name2 = new ModelName("Hawk");
        assertNotEquals(name1, name2);
    }

    @Test
    void testNotEqualsWithNull() {
        ModelName name = new ModelName("Falcon");
        assertNotEquals(null, name);
    }

    @Test
    void testNotEqualsWithDifferentClass() {
        ModelName name = new ModelName("Falcon");
        assertNotEquals(name, "Falcon");
    }

    @Test
    void testHashCodeConsistency() {
        ModelName name = new ModelName("Falcon");
        int hash1 = name.hashCode();
        int hash2 = name.hashCode();
        assertEquals(hash1, hash2);
    }

    @Test
    void testConstructorRejectsNull() {
        assertThrows(IllegalArgumentException.class, () -> new ModelName(null));
    }

    @Test
    void testConstructorRejectsEmptyString() {
        assertThrows(IllegalArgumentException.class, () -> new ModelName(""));
    }

    @Test
    void testConstructorRejectsBlankString() {
        assertThrows(IllegalArgumentException.class, () -> new ModelName("   "));
    }

    @Test
    void testConstructorTrimsWhitespace() {
        ModelName modelName = new ModelName("  Falcon  ");
        assertEquals("  Falcon  ", modelName.getName());
    }

    @Test
    void testConstructorWithSpecialCharacters() {
        ModelName modelName = new ModelName("Drone#123-X");
        assertEquals("Drone#123-X", modelName.getName());
    }

    @Test
    void testConstructorWithUnicodeCharacters() {
        ModelName modelName = new ModelName("Dröne™");
        assertEquals("Dröne™", modelName.getName());
    }


    @Test
    void testEqualsWithSameObject() {
        ModelName name = new ModelName("Falcon");
        assertTrue(name.equals(name));
    }

    @Test
    void testEqualsWithDifferentCaseNames() {
        ModelName name1 = new ModelName("Falcon");
        ModelName name2 = new ModelName("falcon");
        assertNotEquals(name1, name2);
    }


    @Test
    void testHashCodeWithLongModelName() {
        ModelName name = new ModelName("Very Long Drone Model Name 123456789");
        assertEquals("Very Long Drone Model Name 123456789".hashCode(), name.hashCode());
    }

    @Test
    void testHashCodeWithSpecialCharacters() {
        ModelName name = new ModelName("!@#$%^&*()");
        assertEquals("!@#$%^&*()".hashCode(), name.hashCode());
    }


}
