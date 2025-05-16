package domain.valueObjects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Value object representing the end date of an exclusivity period.
 */
@Embeddable
public class ExclusivityEndDate {
    @Column
    private final LocalDate endDate;


    /**
     * Constructs an {@code ExclusivityEndDate} with the specified date.
     *
     * @param endDate the end date of exclusivity; must not be null
     * @throws IllegalArgumentException if {@code endDate} is null
     */
    public ExclusivityEndDate(LocalDate endDate) {
        if (endDate == null)
            throw new IllegalArgumentException("Exclusivity end date cannot be null");
        this.endDate = endDate;
    }

    /**
     * Default constructor for JPA.
     */
    public ExclusivityEndDate() {
        this.endDate = null;
    }

    /**
     * Returns the exclusivity end date.
     *
     * @return the end date
     */
    public LocalDate getEndDate() {
        return endDate;
    }

    /**
     * Checks whether the exclusivity is still active.
     *
     * @return {@code true} if the current date is before or equal to the end date
     */
    public boolean isActive() {
        return LocalDate.now().compareTo(endDate) <= 0;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ExclusivityEndDate)) return false;
        ExclusivityEndDate that = (ExclusivityEndDate) o;
        return Objects.equals(endDate, that.endDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(endDate);
    }

    @Override
    public String toString() {
        return endDate.toString();
    }
}