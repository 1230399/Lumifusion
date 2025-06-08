package domain.drone;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.regex.Pattern;

/**
 * Value object representing a drone's serial number.
 * <p>
 * A serial number is a unique identifier for each drone in the system. It follows
 * a specific format enforced by validation rules:
 * - Must be between 8 and 12 characters long
 * - Can only contain uppercase letters (A-Z) and numbers (0-9)
 * - Must be unique across all drones in the system
 * <p>
 * The serial number is immutable once assigned and serves as a natural identifier
 * for tracking drones throughout their lifecycle.
 *
 * @see Drone The entity that owns this serial number
 */
@Embeddable
public class SerialNumber {
    private static final Pattern SERIAL_NUMBER_PATTERN = Pattern.compile("^[A-Z0-9]{8,12}$");

    @Column(nullable = false, unique = true)
    private String SerialValue;

    /**
     * Default constructor required by JPA.
     */
    public SerialNumber() {
    }

    /**
     * Constructs a SerialNumber with validation.
     *
     * @param SerialValue the serial number string
     */
    public SerialNumber(String SerialValue) {
        if (!isValidSerialNumber(SerialValue)) {
            throw new IllegalArgumentException("Invalid serial number format. Must be 8-12 alphanumeric characters.");
        }
        this.SerialValue = SerialValue.trim().toUpperCase();
    }

    /**
     * Checks if a serial number string is valid.
     *
     * @param serialNumber the serial number string
     * @return true if valid, false otherwise
     */
    public static boolean isValidSerialNumber(String serialNumber) {
        if (serialNumber == null || serialNumber.trim().isEmpty()) {
            return false;
        }
        return SERIAL_NUMBER_PATTERN.matcher(serialNumber.trim()).matches();
    }

    /**
     * Gets the serial number string.
     *
     * @return the serial number
     */
    public String getSerialValue() {
        return SerialValue;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SerialNumber that = (SerialNumber) o;
        return SerialValue.equals(that.SerialValue);
    }

    @Override
    public int hashCode() {
        return SerialValue.hashCode();
    }

    @Override
    public String toString() {
        return SerialValue;
    }
}