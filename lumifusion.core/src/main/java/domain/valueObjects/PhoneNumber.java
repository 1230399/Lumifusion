package domain.valueObjects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;

/**
 * Value object representing a phone number with international format support.
 * This class handles phone number validation and formatting.
 * <p>
 * Features:
 * - International phone number support with country codes
 * - Phone number format validation
 * - Parsing of various phone number formats
 * - Standard format output generation
 * <p>
 * Validation Rules:
 * - Country code must be present and valid
 * - Phone number must be numeric and of valid length
 * - Supports different country-specific formats
 * <p>
 * This is a JPA embeddable value object that can be embedded in other entities.
 */
@Embeddable
public class PhoneNumber {
    /**
     * The country code part of the phone number (e.g., +1, +44)
     */
    @Column
    private final String countryCode;

    /**
     * The local number part without country code
     */
    @Column
    private final String number;

    /**
     * Protected constructor for JPA.
     * Required for JPA entity instantiation.
     */
    protected PhoneNumber() {
        this.countryCode = null;
        this.number = null;
    }

    /**
     * Constructs a PhoneNumber with country code and number.
     *
     * @param countryCode the country code (e.g., "+351")
     * @param number      the phone number
     */
    public PhoneNumber(String countryCode, String number) {
        validateCountryCode(countryCode);
        validatePhoneNumber(number);

        this.countryCode = countryCode;
        this.number = number;
    }

    /**
     * Constructs a PhoneNumber with default country code "+351".
     *
     * @param number the phone number
     */
    public PhoneNumber(String number) {
        this("+351", number);
    }

    private void validateCountryCode(String countryCode) {
        if (countryCode == null || countryCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Country code cannot be null or empty.");
        }

        if (!countryCode.startsWith("+") || !countryCode.substring(1).matches("^[0-9]+$")) {
            throw new IllegalArgumentException("Invalid country code format. Should be like +XXX.");
        }

        if (countryCode.length() < 2 || countryCode.length() > 5) {
            throw new IllegalArgumentException("Country code should be between 2 and 5 characters.");
        }
    }

    private void validatePhoneNumber(String number) {
        if (number == null || number.trim().isEmpty()) {
            throw new IllegalArgumentException("Phone number cannot be null or empty.");
        }

        if (!number.matches("^[0-9\\s\\-()]+$")) {
            throw new IllegalArgumentException("Phone number should contain only digits, spaces, hyphens or parentheses.");
        }

        String digitsOnly = number.replaceAll("[^0-9]", "");
        if (digitsOnly.length() < 6 || digitsOnly.length() > 15) {
            throw new IllegalArgumentException("Phone number should have between 6 and 15 digits.");
        }
    }

    /**
     * Gets the country code.
     *
     * @return the country code
     */
    public String getCountryCode() {
        return countryCode;
    }

    /**
     * Gets the phone number.
     *
     * @return the phone number
     */
    public String getNumber() {
        return number;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PhoneNumber that = (PhoneNumber) o;

        String thisNormalized = countryCode.replaceAll("[^0-9]", "") +
                number.replaceAll("[^0-9]", "");
        String thatNormalized = that.countryCode.replaceAll("[^0-9]", "") +
                that.number.replaceAll("[^0-9]", "");

        return thisNormalized.equals(thatNormalized);
    }

    @Override
    public int hashCode() {
        String normalized = countryCode.replaceAll("[^0-9]", "") +
                number.replaceAll("[^0-9]", "");
        return Objects.hash(normalized);
    }

    @Override
    public String toString() {
        return countryCode + " " + number;
    }
}
