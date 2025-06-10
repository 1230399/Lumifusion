package domain.valueObjects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;

/**
 * Value object representing a textual description.
 */
@Embeddable
public class Description {
    @Column
    private String text;

    /**
     * Protected constructor for JPA.
     */
    protected Description() {
    }

    /**
     * Constructs a {@code Description} with the specified text.
     *
     * @param text the description text; must be non-null, non-blank, and no longer than 1000 characters
     * @throws IllegalArgumentException if the text is null, blank, or exceeds 1000 characters
     */
    public Description(String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("Description cannot be null or empty");
        }
        if (text.length() > 1000) {
            throw new IllegalArgumentException("Description cannot exceed 1000 characters");
        }
        this.text = text.trim();
    }

    /**
     * Returns the description text.
     *
     * @return the trimmed description text
     */
    public String getText() {
        return text;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Description that = (Description) o;
        return Objects.equals(text, that.text);
    }

    @Override
    public int hashCode() {
        return Objects.hash(text);
    }

    @Override
    public String toString() {
        return text;
    }
}
