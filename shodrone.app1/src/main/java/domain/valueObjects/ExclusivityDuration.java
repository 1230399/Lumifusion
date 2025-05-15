package domain.valueObjects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/**
 * Value object representing the exclusivity duration in months.
 */
@Embeddable
public class ExclusivityDuration {
    @Column
    private Integer months;

    /**
     * Protected constructor for JPA.
     */
    protected ExclusivityDuration() {
    }

    /**
     * Constructs an ExclusivityDuration with validation.
     *
     * @param months the number of months
     */
    public ExclusivityDuration(Integer months) {
        if (months == null || months <= 0) {
            throw new IllegalArgumentException("Exclusivity duration must be a positive number of months");
        }
        this.months = months;
    }

    /**
     * Gets the number of months.
     *
     * @return the months
     */
    public Integer getMonths() {
        return months;
    }

    @Override
    public String toString() {
        return months + " month" + (months == 1 ? "" : "s");
    }

    /**
     * Converts seconds to months (approximately).
     * This is used for backward compatibility during migration.
     *
     * @param seconds the duration in seconds
     * @return an ExclusivityDuration object
     */
    public static ExclusivityDuration fromSeconds(Integer seconds) {
        if (seconds == null || seconds <= 0) {
            throw new IllegalArgumentException("Seconds must be a positive number");
        }
        // Approximate conversion: 1 month = 30 days = 2,592,000 seconds
        int months = Math.max(1, Math.round(seconds / 2592000f));
        return new ExclusivityDuration(months);
    }

    /**
     * Converts months to seconds (approximately).
     * This is used for backward compatibility during migration.
     *
     * @return the duration in seconds
     */
    public int toSeconds() {
        // Approximate conversion: 1 month = 30 days = 2,592,000 seconds
        return months * 2592000;
    }
}