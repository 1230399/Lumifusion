package domain.valueObjects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;

@Embeddable
public class Duration {
    @Column
    private int minutes;

    protected Duration() {
    }

    public Duration(int minutes) {
        if (minutes <= 0) {
            throw new IllegalArgumentException("Duration must be greater than zero.");
        }
        this.minutes = minutes;
    }

    public boolean longerThan(Duration other) {
        return this.minutes > other.minutes;
    }

    public boolean sameValueAs(Duration other) {
        return other != null && this.minutes == other.minutes;
    }

    @Override
    public String toString() {
        return minutes + " minutes";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Duration)) return false;
        Duration duration = (Duration) o;
        return minutes == duration.minutes;
    }

    @Override
    public int hashCode() {
        return Objects.hash(minutes);
    }
}
