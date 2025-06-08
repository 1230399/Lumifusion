package domain.valueObjects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;

/**
 * Value object representing a person's name.
 */
@Embeddable
public class Name {
    @Column
    private String firstName;
    @Column
    private String lastName;


    /**
     * Constructs a Name with validation.
     *
     * @param firstName the first name
     * @param lastName  the last name
     */
    public Name(String firstName, String lastName) {
        validateName(firstName, "First name");
        validateName(lastName, "Last name");

        this.firstName = firstName;
        this.lastName = lastName;
    }

    /**
     * Protected constructor for JPA.
     */
    protected Name() {
    }

    /**
     * Validates the given name according to specific rules:
     * <ul>
     *   <li>The name must not be {@code null} or empty.</li>
     *   <li>The name must match the valid name format as defined by {@code isValidNameFormat(String)}.</li>
     *   <li>The name must be at least 2 characters long.</li>
     * </ul>
     *
     * @param name      the name to validate
     * @param fieldName the name of the field being validated, used in exception messages
     * @throws IllegalArgumentException if the name is {@code null}, empty, contains invalid characters,
     *                                  or is shorter than 2 characters
     */
    private void validateName(String name, String fieldName) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be null or empty.");
        }

        if (!isValidNameFormat(name)) {
            throw new IllegalArgumentException(fieldName + " contains invalid characters.");
        }

        if (name.length() < 2) {
            throw new IllegalArgumentException(fieldName + " must be at least 2 characters.");
        }

    }

    /**
     * Validates if the provided name matches the allowed format.
     * <p>
     * The name is considered valid if it contains only:
     * <ul>
     *   <li>Uppercase and lowercase letters (including accented characters)</li>
     *   <li>Apostrophes (')</li>
     *   <li>Spaces</li>
     *   <li>Hyphens (-)</li>
     * </ul>
     *
     * @param name the name string to validate
     * @return {@code true} if the name matches the allowed format; {@code false} otherwise
     */
    private boolean isValidNameFormat(String name) {
        return name.matches("^[A-Za-zÀ-ÖØ-öø-ÿ' -]+$");
    }

    /**
     * Gets the first name.
     *
     * @return the first name
     */
    public String getFirstName() {
        return firstName;
    }

    /**
     * Gets the last name.
     *
     * @return the last name
     */
    public String getLastName() {
        return lastName;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Name name = (Name) o;
        return Objects.equals(firstName, name.firstName) &&
                Objects.equals(lastName, name.lastName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(firstName, lastName);
    }

    @Override
    public String toString() {
        return firstName + " " + lastName;
    }

    /**
     * Gets the full name (first and last).
     *
     * @return the full name
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }
}