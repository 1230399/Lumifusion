package domain.catalogue;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;

@Embeddable
public class DSLCode {
    @Column
    private final String code;

    protected DSLCode() {
        this.code = null;
    }

    public DSLCode(String code) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("DSL code cannot be null or empty");
        }
        this.code = code;
    }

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
