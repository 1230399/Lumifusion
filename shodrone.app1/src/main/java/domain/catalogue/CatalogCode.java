package domain.catalogue;


import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.util.Objects;
import java.util.regex.Pattern;

@Embeddable
public class CatalogCode {
    private static final Pattern CODE_PATTERN = Pattern.compile("^[A-Z]{3}-\\d{4}$");
    @Column
    private final String code;

    protected CatalogCode() {
        this.code = null;
    }

    public CatalogCode(String code) {
        if (!CODE_PATTERN.matcher(code).matches()) {
            throw new IllegalArgumentException("Catalog code must follow the pattern XXX-1234");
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
        CatalogCode that = (CatalogCode) o;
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
