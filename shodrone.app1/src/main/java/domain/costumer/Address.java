package domain.costumer;

import jakarta.persistence.*;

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

    public Address(Street street, City city, Country country, ZipCode zipCode) {
        this.street = street;
        this.city = city;
        this.country = country;
        this.zipCode = zipCode;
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
