package domain.catalogue;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;

/**
 * Value object representing the DSL code for a figure.
 */
@Embeddable
public class DSLCode {
    @Column(nullable = false, columnDefinition = "LONGTEXT")
    private final String code;

    /**
     * Protected constructor for JPA.
     */
    protected DSLCode() {
        this.code = null;
    }

    /**
     * Constructs a DSLCode with validation.
     *
     * @param code the DSL code string
     * @throws IllegalArgumentException if code is null or blank
     */
    public DSLCode(String code) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("DSL code cannot be null or empty");
        }
        this.code = code;
    }

    /**
     * Gets the DSL code string.
     *
     * @return the DSL code
     */
    public String getCode() {
        return code;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DSLCode that = (DSLCode) o;
        return Objects.equals(code, that.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code);
    }

    @Override
    public String toString() {
        return code;
    }
}
