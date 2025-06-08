package domain.valueObjects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;

/**
 * Value object representing a category designation.
 */
@Embeddable
public class Designation {
    @Column
    private final String desi;

    /**
     * Protected constructor for JPA.
     */
    protected Designation() {
        desi = null;
    }

    /**
     * Constructs a Designation with validation.
     *
     * @param designation the designation string
     */
    public Designation(String designation) {
        validateName(designation);
        this.desi = designation;
    }

    /**
     * Validates the provided designation name.
     * <p>
     * This method checks that the name is not null, not empty, does not exceed 50 characters,
     * and contains only valid characters as defined by {@code isValidNameFormat(String)}.
     * </p>
     *
     * @param name the designation name to validate
     * @throws IllegalArgumentException if the name is null, empty, exceeds 50 characters,
     *                                  or contains invalid characters
     */
    private void validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Designation" + " cannot be null or empty.");
        }

        if (!isValidNameFormat(name)) {
            throw new IllegalArgumentException("Designation" + " contains invalid characters.");
        }

        if (name.length() > 50) {
            throw new IllegalArgumentException("Designation" + " cannot exceed 50 characters.");
        }
    }

    /**
     * Validates if the provided name matches the allowed format.
     * The name can contain uppercase and lowercase letters (including accented characters),
     * apostrophes, spaces, and hyphens.
     *
     * @param name the name string to validate
     * @return true if the name matches the allowed format, false otherwise
     */
    private boolean isValidNameFormat(String name) {
        return name.matches("^[A-Za-zÀ-ÖØ-öø-ÿ' -]+$");
    }

    /**
     * Gets the designation string.
     *
     * @return the designation
     */
    public String getDesignation() {
        return desi;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Designation name = (Designation) o;
        return Objects.equals(desi, name.desi);
    }

    @Override
    public int hashCode() {
        return Objects.hash(desi);
    }

    @Override
    public String toString() {
        return desi;
    }
}
