package domain.catalogue;


import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;

@Embeddable
public class DSLVersion {
    @Column
    private final String version;

    protected DSLVersion() {
        this.version = null;
    }

    public DSLVersion(String version) {
        if (version == null || version.isBlank()) {
            throw new IllegalArgumentException("DSL version cannot be null or empty");
        }
        this.version = version;
    }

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
