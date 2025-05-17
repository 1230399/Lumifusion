package domain.costumer;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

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

        // Create an Address with valid Street, City, Country, and ZipCode objects
    @Test
    public void test_create_address_with_valid_components() {
        // Arrange
        Street street = new Street("123 Main St");
        City city = new City("New York");
        Country country = new Country(Country.CountryEnum.PORTUGAL);
        ZipCode zipCode = new ZipCode("12345");

        // Act
        Address address = new Address(street, city, country, zipCode);

        // Assert
        assertNotNull(address);
        assertEquals(street, address.getStreet());
        assertEquals(city, address.getCity());
        assertEquals(country, address.getCountry());
        assertEquals(zipCode, address.getZipCode());
    }

        // Retrieve address components using getters (getStreet, getCity, getCountry, getZipCode)
    @Test
    public void test_retrieve_address_components_using_getters() {
        // Arrange
        Street expectedStreet = new Street("Elm Street 42");
        City expectedCity = new City("Berlin");
        Country expectedCountry = new Country(Country.CountryEnum.GERMANY);
        ZipCode expectedZipCode = new ZipCode("10115");
        Address address = new Address(expectedStreet, expectedCity, expectedCountry, expectedZipCode);

        // Act
        Street actualStreet = address.getStreet();
        City actualCity = address.getCity();
        Country actualCountry = address.getCountry();
        ZipCode actualZipCode = address.getZipCode();

        // Assert
        assertEquals(expectedStreet.getStreet(), actualStreet.toString());
        assertEquals(expectedCity.getCity(), actualCity.toString());
        assertEquals(expectedCountry.getCountry().getName(), actualCountry.toString());
        assertEquals(expectedZipCode.getZip(), actualZipCode.toString());
    }

}
