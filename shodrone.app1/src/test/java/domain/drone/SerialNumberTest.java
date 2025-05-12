package domain.drone;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class SerialNumberTest {

    @Test
    void testConstructor() {
        String value = "DRN12345";
        SerialNumber serialNumber = new SerialNumber(value);
        assertEquals(value, serialNumber.getSerialValue());
    }

    // Default constructor creates a new SerialNumber instance without parameters
    @Test
    public void test_default_constructor_creates_instance() {
        SerialNumber serialNumber = new SerialNumber();

        assertNotNull(serialNumber);
    }

    // Default constructor creates object with null value field
    @Test
    public void test_default_constructor_creates_null_value() {
        SerialNumber serialNumber = new SerialNumber();

        // Use reflection to check the internal state
        try {
            java.lang.reflect.Field valueField = SerialNumber.class.getDeclaredField("SerialValue");
            valueField.setAccessible(true);
            Object value = valueField.get(serialNumber);

            assertNull(value);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Could not access value field: " + e.getMessage());
        }
    }


    @Test
    void testEquals() {
        String value1 = "DRN12345";
        String value2 = "DRN54321";

        SerialNumber serialNumber1 = new SerialNumber(value1);
        SerialNumber serialNumber2 = new SerialNumber(value1);
        SerialNumber serialNumber3 = new SerialNumber(value2);

        // Mesmo valor deve ser igual
        assertEquals(serialNumber1, serialNumber2);

        // Valores diferentes devem ser diferentes
        assertNotEquals(serialNumber1, serialNumber3);

        // Mesmo objeto deve ser igual a si mesmo
        assertEquals(serialNumber1, serialNumber1);

        // Comparar com null deve retornar false
        assertNotEquals(null, serialNumber1);

        // Comparar com objeto de outro tipo deve retornar false
        assertNotEquals(serialNumber1, "String");

    }

    @Test
    void testHashCode() {
        String value1 = "DRN12345";
        String value2 = "DRN54321";

        SerialNumber serialNumber1 = new SerialNumber(value1);
        SerialNumber serialNumber2 = new SerialNumber(value1);
        SerialNumber serialNumber3 = new SerialNumber(value2);

        // Mesmos valores devem ter o mesmo hashCode
        assertEquals(serialNumber1.hashCode(), serialNumber2.hashCode());

        // Valores diferentes devem ter hashCodes diferentes
        assertNotEquals(serialNumber1.hashCode(), serialNumber3.hashCode());

    }

    // Returns the string value of the serial number
    @Test
    public void test_returns_string_value_of_serial_number() {
        SerialNumber serialNumber = new SerialNumber("ABC123XYZ");

        String result = serialNumber.toString();

        assertEquals("ABC123XYZ", result);
    }

}