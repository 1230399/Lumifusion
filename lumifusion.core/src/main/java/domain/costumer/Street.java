package domain.costumer;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;

/**
 * Value object representing a street address.
 */
@Embeddable
public class Street {
    @Column(nullable = false)
    private final String street;

    /**
     * Protected constructor for JPA.
     */
    protected Street() {
        this.street = null;
    }

    /**
     * Constructs a Street with validation.
     *
     * @param street the street name
     */
    public Street(String street) {
        validateStreet(street);
        this.street = street;
    }

    private void validateStreet(String street) {
        if (street == null || street.trim().isEmpty()) {
            throw new IllegalArgumentException("Street name cannot be null or empty");
        }

        if (street.length() < 2) {
            throw new IllegalArgumentException("Street name must be at least 2 characters");
        }

        if (street.length() > 150) {
            throw new IllegalArgumentException("Street name cannot exceed 150 characters");
        }

        if (!isValidStreetFormat(street)) {
            throw new IllegalArgumentException("Street name contains invalid characters");
        }
    }

    private boolean isValidStreetFormat(String street) {
        return street.matches("^[A-Za-zÀ-ÖØ-öø-ÿ0-9\\s\\-'.(),/]+$");
    }

    /**
     * Gets the street name.
     *
     * @return the street name
     */
    public String getStreet() {
        return street;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Street that = (Street) o;
        return Objects.equals(street, that.street);
    }

    @Override
    public int hashCode() {
        return Objects.hash(street);
    }

    @Override
    public String toString() {
        return street;
    }
}