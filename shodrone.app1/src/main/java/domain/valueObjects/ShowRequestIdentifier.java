package domain.valueObjects;

import java.util.Objects;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class ShowRequestIdentifier {

    @Column(name = "showRequestIdentifier", unique = true, nullable = false)
    private String id;

    protected ShowRequestIdentifier() {
        // Para JPA
    }

    private ShowRequestIdentifier(String id) {
        this.id = id;
    }

    // Removido generateNew UUID

    // Novo factory method para o formato SR: 001/2025
    public static ShowRequestIdentifier generateCustomIdentifier(int orderNumber, int year) {
        String formatted = String.format("SR: %03d/%d", orderNumber, year);
        return new ShowRequestIdentifier(formatted);
    }

    public static ShowRequestIdentifier fromString(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("ID não pode ser vazio");
        }
        return new ShowRequestIdentifier(id);
    }

    public String getId() {
        return id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ShowRequestIdentifier)) return false;
        ShowRequestIdentifier that = (ShowRequestIdentifier) o;
        return id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return id;
    }
}
