package domain.valueObjects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;

/**
 * Value object representing a geolocation (latitude and longitude).
 */
@Embeddable
public class Geolocation {
    @Column
    private final double latitude;
    @Column
    private final double longitude;

    /**
     * Constructs a Geolocation with validation.
     *
     * @param latitude  the latitude
     * @param longitude the longitude
     */
    public Geolocation(double latitude, double longitude) {
        if (latitude < -90 || latitude > 90 || longitude < -180 || longitude > 180)
            throw new IllegalArgumentException("Invalid coordinates");
        this.latitude = latitude;
        this.longitude = longitude;
    }

    /**
     * Default constructor for JPA.
     */
    public Geolocation() {
        this.latitude = 0;
        this.longitude = 0;
    }

    /**
     * Gets the latitude.
     *
     * @return the latitude
     */
    public double getLatitude() {
        return latitude;
    }

    /**
     * Gets the longitude.
     *
     * @return the longitude
     */
    public double getLongitude() {
        return longitude;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Geolocation)) return false;
        Geolocation that = (Geolocation) o;
        return Double.compare(latitude, that.latitude) == 0 &&
                Double.compare(longitude, that.longitude) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(latitude, longitude);
    }

    @Override
    public String toString() {
        return latitude + "," + longitude;
    }
}
