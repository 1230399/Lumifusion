package domain.costumer;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;

/**
 * Value object representing a city name.
 */
@Embeddable
public class City {
    @Column(nullable = false)
    private final String city;

    /**
     * Protected constructor for JPA.
     */
    protected City() {
        this.city = null;
    }

    /**
     * Constructs a City with validation.
     *
     * @param city the city name
     */
    public City(String city) {
        validateCity(city);
        this.city = city;
    }

    private void validateCity(String city) {
        if (city == null || city.trim().isEmpty()) {
            throw new IllegalArgumentException("City name cannot be null or empty.");
        }

        if (city.length() < 2) {
            throw new IllegalArgumentException("City name must be at least 2 characters.");
        }

        if (city.length() > 100) {
            throw new IllegalArgumentException("City name cannot exceed 100 characters.");
        }

        if (!isValidCityFormat(city)) {
            throw new IllegalArgumentException("City name contains invalid characters.");
        }
    }

    private boolean isValidCityFormat(String city) {
        return city.matches("^[A-Za-zÀ-ÖØ-öø-ÿ\\s\\-'.]+$");
    }

    /**
     * Gets the city name.
     *
     * @return the city name
     */
    public String getCity() {
        return city;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        City that = (City) o;
        return Objects.equals(city, that.city);
    }

    @Override
    public int hashCode() {
        return Objects.hash(city);
    }

    @Override
    public String toString() {
        return city;
    }
}