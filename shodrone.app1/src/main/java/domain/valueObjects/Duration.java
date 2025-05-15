package domain.valueObjects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;

/**
 * Value object representing a duration in seconds.
 */
@Embeddable
public class Duration {
    @Column
    private int seconds;

    /**
     * Protected constructor for JPA.
     */
    protected Duration() {
    }

    /**
     * Constructs a Duration with validation.
     *
     * @param seconds the duration in seconds
     */
    public Duration(int seconds) {
        if (seconds <= 0) {
            throw new IllegalArgumentException("Duration must be positive");
        }
        if (seconds > 86400) { // 24 hours
            throw new IllegalArgumentException("Duration cannot exceed 24 hours");
        }
        this.seconds = seconds;
    }

    /**
     * Factory method to create a Duration from minutes.
     *
     * @param minutes the duration in minutes
     * @return a Duration object
     */
    public static Duration fromMinutes(int minutes) {
        return new Duration(minutes * 60);
    }

    /**
     * Gets the duration in seconds.
     *
     * @return the duration in seconds
     */
    public int getSeconds() {
        return seconds;
    }

    /**
     * Gets the duration in minutes.
     *
     * @return the duration in minutes
     */
    public double getMinutes() {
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
