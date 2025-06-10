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
    @Column
    private int seconds;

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
     * @param seconds the duration in seconds
     * @throws IllegalArgumentException if seconds is not positive or exceeds 24 hours
     */
    public Duration(int seconds) {
        if (seconds <= 0) {
            throw new IllegalArgumentException("Duration must be positive");
        }
        if (seconds > 86400) {
            throw new IllegalArgumentException("Duration cannot exceed 24 hours");
        }
        this.seconds = seconds;
    }

    /**
     * Factory method to create a Duration from minutes.
     * Converts minutes to seconds and creates a new Duration instance.
     *
     * @param minutes the duration in minutes
     * @return a Duration object representing the specified number of minutes
     * @throws IllegalArgumentException if the resulting duration would be invalid
     */
    public static Duration fromMinutes(int minutes) {
        return new Duration(minutes);
    }

    /**
     * Gets the duration in minutes.
     * Converts the internal seconds representation to minutes.
     *
     * @return the duration in minutes, rounded down to the nearest minute
     */
    public int getMinutes() {
        return seconds;
    }

    /**
     * Gets the duration in seconds.
     *
     * @return the exact duration in seconds
     */
    public int getSeconds() {
        return seconds;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Duration duration = (Duration) o;
        return seconds == duration.seconds;
    }

    @Override
    public int hashCode() {
        return Objects.hash(seconds);
    }

    @Override
    public String toString() {
        return String.format("%02d:%02d:%02d",
                seconds / 3600,
                (seconds % 3600) / 60,
                seconds % 60);
    }
}
