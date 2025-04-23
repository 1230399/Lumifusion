package domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.regex.Pattern;

@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PhoneNumber {

    // Allows international format with optional + prefix, country code, and 7-15 digits
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+?[0-9]{1,4}[0-9]{7,15}$");

    @Column(name = "phone_number")
    private String value;

    public PhoneNumber(String value) {
        if (!validate(value)) {
            throw new IllegalArgumentException("Invalid phone number format");
        }
        this.value = value;
    }

    /**
     * Validates the phone number format
     *
     * @param phoneNumber the phone number to validate
     * @return true if valid
     */
    public static boolean validate(String phoneNumber) {
        return phoneNumber != null && PHONE_PATTERN.matcher(phoneNumber).matches();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PhoneNumber that = (PhoneNumber) o;
        // Remove all non-digits for comparison
        String thisDigits = value.replaceAll("\\D", "");
        String thatDigits = that.value.replaceAll("\\D", "");
        return thisDigits.equals(thatDigits);
    }

    @Override
    public int hashCode() {
        // Hash only the digits
        return value.replaceAll("\\D", "").hashCode();
    }

    @Override
    public String toString() {
        return value;
    }
}