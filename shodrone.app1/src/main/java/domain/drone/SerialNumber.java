package domain.drone;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.regex.Pattern;

/**
 * Value object representing a serial number
 */
@Embeddable
public class SerialNumber {
    private static final Pattern SERIAL_NUMBER_PATTERN = Pattern.compile("^[A-Z0-9]{8,12}$");

    @Column(name = "serial_number", nullable = false, unique = true)
    private String value;

    // Default constructor required by JPA
    public SerialNumber() {
    }

    public SerialNumber(String value) {
        if (!isValidSerialNumber(value)) {
            throw new IllegalArgumentException("Invalid serial number format. Must be 8-12 alphanumeric characters.");
        }
        this.value = value.trim().toUpperCase();
    }

    public static boolean isValidSerialNumber(String serialNumber) {
        if (serialNumber == null || serialNumber.trim().isEmpty()) {
            return false;
        }
        return SERIAL_NUMBER_PATTERN.matcher(serialNumber.trim()).matches();
    }

    public String getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SerialNumber that = (SerialNumber) o;
        return value.equals(that.value);
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }

    @Override
    public String toString() {
        return value;
    }
}