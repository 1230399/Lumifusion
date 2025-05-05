package domain.valueObjects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;

@Embeddable
public class NumberOfDrones {
    @Column
    private int value;

    protected NumberOfDrones() {
    }

    public NumberOfDrones(int value) {
        if (value <= 0) {
            throw new IllegalArgumentException("Number of drones must be greater than zero.");
        }
        this.value = value;
    }

    public boolean sameValueAs(NumberOfDrones other) {
        return other != null && this.value == other.value;
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof NumberOfDrones)) return false;
        NumberOfDrones that = (NumberOfDrones) o;
        return value == that.value;
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}
