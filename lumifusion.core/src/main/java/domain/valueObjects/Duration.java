package domain.valueObjects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;

/**
 * Value object representing a duration of time.
 * This class enforces validation rules for time durations:
 * - Must be positive
 * - Cannot exceed 24 hours (86400 seconds)
 * Provides methods for creating and manipulating durations in both seconds and minutes.
 */
@Embeddable
public class Duration {
    /**
     * The duration in seconds
     */
    @Column(nullable = false)
    private int minutes;

    /**
     * Protected constructor for JPA.
     * Required for JPA entity instantiation.
     */
    protected Duration() {
    }

    /**
     * Constructs a Duration with validation.
     * Enforces that the duration is positive and does not exceed 24 hours.
     *
     * @param minutes the duration in seconds
     * @throws IllegalArgumentException if seconds is not positive or exceeds 24 hours
     */
    public Duration(int minutes) {
        if (minutes <= 0) {
            throw new IllegalArgumentException("Duration must be positive");
        }
        if (minutes > 1440) {
            throw new IllegalArgumentException("Duration cannot exceed 24 hours");
        }
        this.minutes = minutes;
    }

    /**
     * Gets the duration in seconds.
     *
     * @return the exact duration in seconds
     */
    public int getMinutes() {
        return minutes;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Duration duration = (Duration) o;
        return minutes == duration.minutes;
    }

    @Override
    public int hashCode() {
        return Objects.hash(minutes);
    }

    @Override
    public String toString() {
        return String.format("%02d:%02d:%02d",
                minutes / 3600,
                (minutes % 3600) / 60,
                minutes % 60);
    }
}
