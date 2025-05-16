package domain.valueObjects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;


/**
 * Value object representing a unique identifier for a show request.
 * The format is typically "SR: XXX/YYYY".
 */
@Embeddable
public class ShowRequestIdentifier {

    @Column(name = "showRequestIdentifier", unique = true, nullable = false)
    private String id;


    /**
     * Protected constructor for JPA.
     */
    protected ShowRequestIdentifier() {
    }

    /**
     * Private constructor used internally.
     *
     * @param id the identifier string
     */
    private ShowRequestIdentifier(String id) {
        this.id = id;
    }


    /**
     * Factory method to generate a custom-formatted identifier.
     *
     * @param orderNumber the sequential order number
     * @param year        the year of the request
     * @return a new {@code ShowRequestIdentifier} in the format "SR: 001/2025"
     */
    public static ShowRequestIdentifier generateCustomIdentifier(int orderNumber, int year) {
        String formatted = String.format("SR: %03d/%d", orderNumber, year);
        return new ShowRequestIdentifier(formatted);
    }

    /**
     * Returns the identifier string.
     *
     * @return the show request identifier
     */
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
