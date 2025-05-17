package domain.costumer;

import jakarta.persistence.*;
import utils.NotificationService;

/**
 * Entity representing a postal address.
 */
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

    /**
     * Default constructor for JPA.
     */
    public Address() {
    }

    /**
     * Constructs an Address with all fields.
     *
     * @param street  the street
     * @param city    the city
     * @param country the country
     * @param zipCode the zip code
     */
    public Address(Street street, City city, Country country, ZipCode zipCode) {
        try {
            if (street == null || city == null || country == null || zipCode == null) {
                throw new IllegalArgumentException("All fields must be provided");
            }
            this.street = street;
            this.city = city;
            this.country = country;
            this.zipCode = zipCode;
        } catch (Exception e) {
            NotificationService.error("Error creating representative " + e.getMessage());
        }
    }

    /**
     * Gets the address ID.
     *
     * @return the ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Gets the zip code.
     *
     * @return the zip code
     */
    public ZipCode getZipCode() {
        return zipCode;
    }

    /**
     * Gets the country.
     *
     * @return the country
     */
    public Country getCountry() {
        return country;
    }

    /**
     * Gets the street.
     *
     * @return the street
     */
    public Street getStreet() {
        return street;
    }

    /**
     * Gets the city.
     *
     * @return the city
     */
    public City getCity() {
        return city;
    }
}
