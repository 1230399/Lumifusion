package domain.costumer;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import domain.costumer.*;

class AddressTest {

    @Test
    void shouldCreateValidAddress() {
        Street street = new Street("Rua Principal, 123");
        City city = new City("Lisboa");
        Country country = new Country("Portugal");
        ZipCode zipCode = new ZipCode("1234-567");

        Address address = new Address(street, city, country, zipCode);

        assertNotNull(address);
        assertEquals(street, address.getStreet());
        assertEquals(city, address.getCity());
        assertEquals(country, address.getCountry());
        assertEquals(zipCode, address.getZipCode());
    }

    @Test
    void shouldFailWhenStreetIsNull() {
        City city = new City("Porto");
        Country country = new Country("Portugal");
        ZipCode zipCode = new ZipCode("1234-567");

        assertThrows(IllegalArgumentException.class, () -> new Street(null));
    }

    @Test
    void shouldFailWhenCityIsEmpty() {
        assertThrows(IllegalArgumentException.class, () -> new City(" "));
    }

    @Test
    void shouldFailWhenZipCodeIsInvalidFormat() {
        assertThrows(IllegalArgumentException.class, () -> new ZipCode("12A45"));
    }

    @Test
    void shouldFailWhenCountryIsInvalid() {
        assertThrows(IllegalArgumentException.class, () -> new Country("Atlantis"));
    }

    @Test
    void shouldFailWhenAnyValueObjectIsNullInAddress() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Address(new Street(null), new City("Lisboa"), new Country("Portugal"), new ZipCode("1234-567"));
        });
        assertThrows(IllegalArgumentException.class, () -> {
            new Address(new Street("Rua A"), new City(null), new Country("Portugal"), new ZipCode("1234-567"));
        });
        assertThrows(IllegalArgumentException.class, () -> {
            new Address(new Street("Rua A"), new City("Lisboa"), new Country((Country.CountryEnum) null), new ZipCode("1234-567"));
        });
        assertThrows(IllegalArgumentException.class, () -> {
            new Address(new Street("Rua A"), new City("Lisboa"), new Country("Portugal"), new ZipCode(null));
        });
    }
}
