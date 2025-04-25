package domain.costumer;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;

@Embeddable
public class ZipCode {
    @Column
    private String zip;

    protected ZipCode() {
    }

    public ZipCode(String zip) {
        validateZipCode(zip);
        this.zip = zip;
    }

    public String getZip() {
        return zip;
    }

    private void validateZipCode(String va) {
        if (va == null || !va.matches("\\d{5}(-\\d{4})?")) {
            throw new IllegalArgumentException("Invalid zip code format. Expected format: 12345 or 12345-6789");
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ZipCode)) return false;
        ZipCode zipCode = (ZipCode) o;
        return Objects.equals(zip, zipCode.zip);
    }

    @Override
    public int hashCode() {
        return Objects.hash(zip);
    }

    @Override
    public String toString() {
        return zip;
    }
}
