package domain.showProposal;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;

@Embeddable
public class ShowDSLVersion {
    @Column
    private final String versionDSLShow;

    /**
     * Protected constructor for JPA.
     */
    protected ShowDSLVersion() {
        this.versionDSLShow = null;
    }

    /**
     * Constructs a ShowDSLVersion with validation.
     *
     * @param version the DSL versionDSLShow string
     * @throws IllegalArgumentException if versionDSLShow is null or blank
     */
    public ShowDSLVersion(String version) {
        if (version == null || version.isBlank()) {
            throw new IllegalArgumentException("DSL versionDSLShow cannot be null or empty");
        }
        this.versionDSLShow = version;
    }


    /**
     * Gets the DSL versionDSLShow string.
     *
     * @return the DSL versionDSLShow
     */
    public String getVersionDSLShow() {
        return versionDSLShow;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ShowDSLVersion that = (ShowDSLVersion) o;
        return Objects.equals(versionDSLShow, that.versionDSLShow);
    }

    @Override
    public int hashCode() {
        return Objects.hash(versionDSLShow);
    }

    @Override
    public String toString() {
        return versionDSLShow;
    }
}
