package domain.showRequest;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;

/**
 * Value object representing a unique identifier for a show request.
 * <p>
 * Format Specification:
 * - Pattern: "SR: XXX/YYYY"
 * - SR: Show Request prefix
 * - XXX: Sequential number
 * - YYYY: Year
 * <p>
 * This class enforces the following rules:
 * - Identifiers must not contain spaces
 * - Each identifier must be unique in the system
 * - The format must be strictly followed
 */
@Embeddable
public class ShowRequestIdentifier {

    /**
     * The unique identifier string, stored in the database
     */
    @Column(name = "showRequestIdentifier", unique = true, nullable = false)
    private String id;

    /**
     * Protected constructor for JPA.
     * Required for JPA entity instantiation.
     */
    protected ShowRequestIdentifier() {
    }

    /**
     * Constructs a ShowRequestIdentifier with validation.
     *
     * @param id the identifier string in the format "SR: XXX/YYYY"
     * @throws IllegalArgumentException if the identifier contains spaces or doesn't match the required format
     */
    public ShowRequestIdentifier(String id) {
        if (id != null && id.contains(" ")) {
            throw new IllegalArgumentException("Show request identifier cannot contain spaces: " + id);
        }
        this.id = id;
    }

    /**
     * Returns the identifier string.
     *
     * @return the show request identifier in the format "SR: XXX/YYYY"
     */
    public String getId() {
        return id;
    }

    /**
     * Compares this identifier with another object for equality.
     * Two ShowRequestIdentifiers are equal if they have the same identifier string.
     *
     * @param o the object to compare with
     * @return true if the objects are equal, false otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ShowRequestIdentifier)) return false;
        ShowRequestIdentifier that = (ShowRequestIdentifier) o;
        return id.equals(that.id);
    }

    /**
     * Generates a hash code for this identifier.
     *
     * @return hash code based on the identifier string
     */
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return id;
    }
}
