package domain.costumer;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;

@Embeddable
public class VatNumber {
    @Column
    private String vat;

    protected VatNumber() {
    }

    public VatNumber(String vat) {
        if (vat == null) {
            throw new IllegalArgumentException("VAT can't be null.");
        }
        vat = vat.toUpperCase();
        if (!vat.matches("^[A-Z]{2}[A-Z0-9]{2,12}$")) {
            throw new IllegalArgumentException("Invalid VAT number format. Expected format: 2-letter country code followed by 2–12 alphanumeric characters.");
        }
        this.vat = vat;
    }

    public String getVat() {
        return vat;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof VatNumber)) return false;
        VatNumber vatNumber = (VatNumber) o;
        return Objects.equals(vat, vatNumber.vat);
    }

    @Override
    public int hashCode() {
        return Objects.hash(vat);
    }

    @Override
    public String toString() {
        return vat;
    }
}
