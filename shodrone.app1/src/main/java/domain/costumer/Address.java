package domain.costumer;

import jakarta.persistence.*;
import utils.NotificationService;

@Entity
public class Address {
    @Id
    @Column
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column
    private City city;
    @Column
    private Street street;
    @Column
    private Country country;
    @Column
    private ZipCode zipCode;

    public Address() {
    }

    public Address(String street, String city, String country, String zipCode) {
        try {
            this.street = new Street(street);
            this.city = new City(city);
            this.country = new Country(country);
            this.zipCode = new ZipCode(zipCode);
        } catch (Exception e) {
            NotificationService.error(e.getMessage());
        }
    }

    public Long getId() {
        return id;
    }

    public ZipCode getZipCode() {
        return zipCode;
    }

    public Country getCountry() {
        return country;
    }

    public Street getStreet() {
        return street;
    }

    public City getCity() {
        return city;
    }
}
