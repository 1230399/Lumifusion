package domain.showRequest;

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
     * Constructs a {@code NumberOfDrones} with validation.
     *
     * @param nod the number of drones; must be greater than zero
     * @throws IllegalArgumentException if {@code nod} is zero or negative
     */
    public NumberOfDrones(int nod) {
        if (nod <= 0) {
            throw new IllegalArgumentException("Number of drones must be greater than zero.");
        }
        this.nod = nod;
    }

    public int numberCount() {
        return nod;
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
