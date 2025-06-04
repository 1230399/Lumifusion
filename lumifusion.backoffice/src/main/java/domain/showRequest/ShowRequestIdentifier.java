package domain.showRequest;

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
     * @throws IllegalArgumentException if the identifier contains spaces
     */
    public ShowRequestIdentifier(String id) {
        if (id != null && id.contains(" ")) {
            throw new IllegalArgumentException("Show request identifier cannot contain spaces: " + id);
        }
        this.id = id;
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
