package domain.figureCategory;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;

@Embeddable
public class Designation {
    @Column
    private final String desi;

    protected Designation() {
        desi = null;
    }

    public Designation(String designation) {
        validateName(designation, "Designation");
        this.desi = designation;
    }

    private void validateName(String name, String fieldName) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be null or empty.");
        }

        if (!isValidNameFormat(name)) {
            throw new IllegalArgumentException(fieldName + " contains invalid characters.");
        }

        if (name.length() > 50) {
            throw new IllegalArgumentException(fieldName + " cannot exceed 50 characters.");
        }
    }

    private boolean isValidNameFormat(String name) {
        return name.matches("^[A-Za-zÀ-ÖØ-öø-ÿ' -]+$");
    }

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
