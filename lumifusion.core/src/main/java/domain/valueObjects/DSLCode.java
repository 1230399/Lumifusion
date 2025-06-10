package domain.valueObjects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;

/**
 * Value object representing Domain-Specific Language (DSL) code used in the system.
 * This class encapsulates the DSL code used for defining drone show figures and animations.
 * <p>
 * Features:
 * - Long text storage support for complex DSL definitions
 * - Code validation and formatting
 * - Immutable value object pattern
 * <p>
 * Usage:
 * - Storing figure definitions
 * - Defining show animations
 * - Specifying drone movement patterns
 * <p>
 * This is a JPA embeddable value object that can be embedded in other entities.
 * Uses LONGTEXT column type to support large DSL code blocks.
 */
@Embeddable
public class DSLCode {
    /**
     * The actual DSL code content.
     * Stored as LONGTEXT to accommodate large code blocks.
     */
    @Column(columnDefinition = "LONGTEXT")
    private final String code;

    /**
     * Protected constructor for JPA.
     * Required for JPA entity instantiation.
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
