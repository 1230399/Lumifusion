package domain.drone;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;

/**
 * Value object representing the reason for removing a drone from inventory.
 * <p>
 * This value object captures the business justification when a drone is permanently
 * removed from the active inventory. Common reasons might include:
 * - Irreparable damage
 * - End of service life
 * - Obsolescence
 * - Lost or destroyed
 * <p>
 * The removal reason is required when changing a drone's status to REMOVED and
 * is stored along with the removal date for auditing and reporting purposes.
 *
 * @see Drone The entity that owns this removal reason
 * @see DroneStatus.REMOVED The status indicating a removed drone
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
        validateReason(removalValue);
        this.removalValue = removalValue;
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
