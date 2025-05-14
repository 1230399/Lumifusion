package domain.valueObjects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;

/**
 * Value object representing the number of drones.
 */
@Embeddable
public class NumberOfDrones {
    @Column
    private int nod;

    /**
     * Protected constructor for JPA.
     */
    protected NumberOfDrones() {
    }

    /**
     * Constructs a NumberOfDrones with validation.
     *
     * @param nod the number of drones
     */
    public NumberOfDrones(int nod) {
        if (nod <= 0) {
            throw new IllegalArgumentException("Number of drones must be greater than zero.");
        }
        this.nod = nod;
    }

    /**
     * Checks if this value is the same as another NumberOfDrones.
     *
     * @param other the other NumberOfDrones
     * @return true if same value
     */
    public boolean sameValueAs(NumberOfDrones other) {
        return other != null && this.nod == other.nod;
    }

    @Override
    public String toString() {
        return String.valueOf(nod);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof NumberOfDrones)) return false;
        NumberOfDrones that = (NumberOfDrones) o;
        return nod == that.nod;
    }

    @Override
    public int hashCode() {
        return Objects.hash(nod);
    }
}
