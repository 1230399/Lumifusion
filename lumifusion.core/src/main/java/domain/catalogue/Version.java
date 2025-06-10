package domain.catalogue;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;

/**
 * Value object representing the version of a figure.
 */
@Embeddable
public class Version {
    @Column(nullable = false)
    private final String valueVersion;

    /**
     * Protected constructor for JPA.
     */
    protected Version() {
        this.valueVersion = null;
    }

    /**
     * Constructs a Version with validation.
     *
     * @param valueVersion the version string
     * @throws IllegalArgumentException if valueVersion is null or blank
     */
    public Version(String valueVersion) {
        if (valueVersion == null || valueVersion.isBlank()) {
            throw new IllegalArgumentException("Version cannot be null or empty");
        }
        this.valueVersion = valueVersion;
    }

    /**
     * Gets the version string.
     *
     * @return the version
     */
    public String getValueVersion() {
        return valueVersion;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Version that = (Version) o;
        return Objects.equals(valueVersion, that.valueVersion);
    }

    @Override
    public int hashCode() {
        return Objects.hash(valueVersion);
    }

    @Override
    public String toString() {
        return valueVersion;
    }
}
