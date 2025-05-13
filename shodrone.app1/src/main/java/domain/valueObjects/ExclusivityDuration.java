package domain.valueObjects;

import jakarta.persistence.Embeddable;

@Embeddable
public class ExclusivityDuration {
    private Integer months;

    // Required by JPA
    protected ExclusivityDuration() {
    }

    public ExclusivityDuration(Integer months) {
        if (months == null || months <= 0) {
            throw new IllegalArgumentException("Exclusivity duration must be a positive number of months");
        }
        this.months = months;
    }

    public Integer getMonths() {
        return months;
    }

    @Override
    public String toString() {
        return months + " month" + (months == 1 ? "" : "s");
    }

    /**
     * Converts seconds to months (approximately)
     * This is used for backward compatibility during migration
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
     * Converts months to seconds (approximately)
     * This is used for backward compatibility during migration
     */
    public int toSeconds() {
        // Approximate conversion: 1 month = 30 days = 2,592,000 seconds
        return months * 2592000;
    }
}