package domain.costumer;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class VatNumberTest {

    @Test
    void shouldCreateValidVatNumber() {
        VatNumber vat = new VatNumber("PT123456789");
        assertEquals("PT123456789", vat.getVat());
    }

    @Test
    void shouldNormalizeToUpperCase() {
        VatNumber vat = new VatNumber("pt123abc");
        assertEquals("PT123ABC", vat.getVat());
    }

    @Test
    void shouldFailWhenVatIsNull() {
        assertThrows(IllegalArgumentException.class, () -> new VatNumber(null));
    }

    @Test
    void shouldFailWhenVatHasNoCountryCode() {
        assertThrows(IllegalArgumentException.class, () -> new VatNumber("12345678"));
    }

    @Test
    void shouldFailWhenVatIsTooShort() {
        assertThrows(IllegalArgumentException.class, () -> new VatNumber("P1"));
    }

    @Test
    void shouldFailWhenVatIsTooLong() {
        assertThrows(IllegalArgumentException.class, () -> new VatNumber("PT123456789012345"));
    }

    @Test
    void shouldFailWhenCountryCodeIsInvalid() {
        assertThrows(IllegalArgumentException.class, () -> new VatNumber("1P12345678"));
        assertThrows(IllegalArgumentException.class, () -> new VatNumber("P_12345678"));
    }

    @Test
    void shouldAcceptMaxLength() {
        VatNumber vat = new VatNumber("DEABCDEFGHIJKL"); // 2+12 = 14 chars
        assertEquals("DEABCDEFGHIJKL", vat.getVat());
    }

    @Test
    void shouldFailWhenContainsSymbols() {
        assertThrows(IllegalArgumentException.class, () -> new VatNumber("PT123-456"));
        assertThrows(IllegalArgumentException.class, () -> new VatNumber("PT123.456"));
        assertThrows(IllegalArgumentException.class, () -> new VatNumber("PT123 456"));
    }

    @Test
    void shouldBeEqualWhenSameVat() {
        VatNumber vat1 = new VatNumber("PT123456789");
        VatNumber vat2 = new VatNumber("PT123456789");
        assertEquals(vat1, vat2);
    }

    @Test
    void shouldNotBeEqualWhenDifferentVat() {
        VatNumber vat1 = new VatNumber("PT123456789");
        VatNumber vat2 = new VatNumber("PT987654321");
        assertNotEquals(vat1, vat2);
    }

    @Test
    void toStringShouldReturnVat() {
        VatNumber vat = new VatNumber("PT123456789");
        assertEquals("PT123456789", vat.toString());
    }

    @Test
    void hashCodeShouldBeEqualForSameVat() {
        VatNumber vat1 = new VatNumber("PT123456789");
        VatNumber vat2 = new VatNumber("PT123456789");
        assertEquals(vat1.hashCode(), vat2.hashCode());
    }

    @Test
    void hashCodeShouldBeDifferentForDifferentVat() {
        VatNumber vat1 = new VatNumber("PT123456789");
        VatNumber vat2 = new VatNumber("PT987654321");
        assertNotEquals(vat1.hashCode(), vat2.hashCode());
    }

}
