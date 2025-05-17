package domain.costumer;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;

/**
 * Value object representing a ZIP code.
 */
@Embeddable
public class ZipCode {
    @Column(nullable = false)
    private String zip;

    /**
     * Protected constructor for JPA.
     */
    protected ZipCode() {
    }

    /**
     * Constructs a ZipCode with validation.
     *
     * @param zip the zip code string
     */
    public ZipCode(String zip) {
        validateZipCode(zip);
        this.zip = zip;
    }

    /**
     * Gets the zip code string.
     *
     * @return the zip code
     */
    public String getZip() {
        return zip;
    }

    /**
     * Validates that the provided zip code is in a valid format.
     * Valid formats are:
     * - US format: 5 digits (12345) or 5 digits followed by hyphen and 4 digits (12345-6789)
     * - Non-US format: 4 digits (1234) or 4 digits followed by hyphen and 3 digits (1234-567)
     *
     * @param zipCode the zip code to validate
     * @throws IllegalArgumentException if the zip code format is invalid
     */
    private void validateZipCode(String zipCode) {
        if (zipCode == null || !(zipCode.matches("\\d{5}(-\\d{4})?") || zipCode.matches("\\d{4}(-\\d{3})?"))) {
            throw new IllegalArgumentException("Invalid zip code format. Expected format: 12345 or 12345-6789 or 1234 or 1234-567");
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ZipCode)) return false;
        ZipCode zipCode = (ZipCode) o;
        return Objects.equals(zip, zipCode.zip);
    }

    @Override
    public int hashCode() {
        return Objects.hash(zip);
    }

    @Override
    public String toString() {
        return zip;
    }
}
