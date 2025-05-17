package domain.drone;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import utils.NotificationService;

import java.util.Objects;

/**
 * Value object representing the reason for removing a drone from inventory.
 */
@Embeddable
public class RemovalReason {

    @Column
    private String removalValue;

    /**
     * Default constructor for JPA.
     */
    public RemovalReason() {
    }

    /**
     * Constructs a RemovalReason with validation.
     *
     * @param removalValue the reason string
     */
    public RemovalReason(String removalValue) {
        try {
            validateReason(removalValue);
            this.removalValue = removalValue;
        }catch (Exception e) {
            NotificationService.error("Error creating representative "+ e.getMessage());
        }
    }

    private void validateReason(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Removal reason cannot be empty");
        }

        if (value.length() > 255) {
            throw new IllegalArgumentException("Removal reason must be less than 255 characters");
        }
    }

    /**
     * Gets the removal reason string.
     *
     * @return the removal reason
     */
    public String getRemovalValue() {
        return removalValue;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RemovalReason that = (RemovalReason) o;
        return Objects.equals(removalValue, that.removalValue);
    }

    @Override
    public int hashCode() {
        return Objects.hash(removalValue);
    }

    @Override
    public String toString() {
        return removalValue;
    }
}
