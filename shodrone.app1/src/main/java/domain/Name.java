package domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Name {

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    public Name(String firstName, String lastName) {
        if (!validate(firstName, lastName)) {
            throw new IllegalArgumentException("Invalid name format");
        }
        this.firstName = firstName;
        this.lastName = lastName;
    }

    /**
     * Get the full name
     *
     * @return first name and last name combined
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }

    /**
     * Validates the name format
     *
     * @param firstName the first name
     * @param lastName the last name
     * @return true if valid
     */
    public static boolean validate(String firstName, String lastName) {
        return firstName != null && !firstName.trim().isEmpty() &&
               lastName != null && !lastName.trim().isEmpty();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Name name = (Name) o;
        return firstName.equalsIgnoreCase(name.firstName) && lastName.equalsIgnoreCase(name.lastName);
    }

    @Override
    public int hashCode() {
        return 31 * firstName.toLowerCase().hashCode() + lastName.toLowerCase().hashCode();
    }

    @Override
    public String toString() {
        return getFullName();
    }
}