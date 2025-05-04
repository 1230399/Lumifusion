package domain.drone;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;

/**
 * Value object representing the reason for removing a drone from inventory
 */
@Embeddable
public class RemovalReason {

    @Column(name = "removal_reason")
    private String value;

    public RemovalReason() {
    }

    public RemovalReason(String value) {
        validateReason(value);
        this.value = value;
    }

    private void validateReason(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Removal reason cannot be empty");
        }

        if (value.length() > 255) {
            throw new IllegalArgumentException("Removal reason must be less than 255 characters");
        }
    }

    public String getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RemovalReason that = (RemovalReason) o;
        return Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
