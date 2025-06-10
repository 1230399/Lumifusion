package domain.catalogue;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Value object representing a catalog code for a figure.
 */
@Embeddable
public class CatalogCode {
    private static final Pattern CODE_PATTERN = Pattern.compile("^FG-[a-zA-Z0-9]{8}$");
    @Column(nullable = false)
    private final String ccode;

    /**
     * Protected constructor for JPA.
     */
    protected CatalogCode() {
        this.ccode = null;
    }

    /**
     * Constructs a CatalogCode with validation.
     *
     * @param ccode the catalog code string
     * @throws IllegalArgumentException if the code does not match the required pattern
     */
    public CatalogCode(String ccode) {
        if (!CODE_PATTERN.matcher(ccode).matches()) {
            throw new IllegalArgumentException("Catalog code must follow the pattern FG-12309874");
        }
        this.ccode = ccode;
    }

    /**
     * Gets the catalog code string.
     *
     * @return the catalog code
     */
    public String getCcode() {
        return ccode;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CatalogCode that = (CatalogCode) o;
        return Objects.equals(ccode, that.ccode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(ccode);
    }

    @Override
    public String toString() {
        return ccode;
    }
}
