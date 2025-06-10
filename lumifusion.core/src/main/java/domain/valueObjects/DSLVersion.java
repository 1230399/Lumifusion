package domain.valueObjects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;

/**
 * Value object representing the DSL version for a figure.
 */
@Embeddable
public class DSLVersion {
    @Column
    private final String version;

    /**
     * Protected constructor for JPA.
     */
    protected DSLVersion() {
        this.version = null;
    }

    /**
     * Constructs a DSLVersion with validation.
     *
     * @param version the DSL version string
     * @throws IllegalArgumentException if version is null, blank or doesn't match pattern "DSL version X.Y.Z;"
     */
    public DSLVersion(String version) {
        if (version == null || version.isBlank()) {
            throw new IllegalArgumentException("DSL version cannot be null or empty");
        }
        this.version = version;
    }

    /**
     * Gets the DSL version string.
     *
     * @return the DSL version
     */
    public String getVersion() {
        return version;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DSLVersion that = (DSLVersion) o;
        return Objects.equals(version, that.version);
    }

    @Override
    public int hashCode() {
        return Objects.hash(version);
    }

    @Override
    public String toString() {
        return version;
    }
}
