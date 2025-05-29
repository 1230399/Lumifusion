package domain.representative;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;

/**
 * Value object representing the position of a representative.
 */
@Embeddable
public class Position {
    @Column
    private final String position;

    /**
     * Protected constructor for JPA.
     */
    protected Position() {
        this.position = null;
    }

    /**
     * Constructs a Position with validation.
     *
     * @param position the position string
     */
    public Position(String position) {
        validatePosition(position);
        this.position = position;
    }

    private void validatePosition(String position) {
        if (position == null || position.trim().isEmpty()) {
            throw new IllegalArgumentException("Position cannot be null or empty.");
        }

        if (position.length() < 2) {
            throw new IllegalArgumentException("Position must be at least 2 characters.");
        }

        if (position.length() > 50) {
            throw new IllegalArgumentException("Position cannot exceed 50 characters.");
        }

        if (!isValidPositionFormat(position)) {
            throw new IllegalArgumentException("Position contains invalid characters.");
        }
    }

    private boolean isValidPositionFormat(String position) {
        return position.matches("^[A-Za-zÀ-ÖØ-öø-ÿ\\s\\-&./()]+$");
    }

    /**
     * Gets the position string.
     *
     * @return the position
     */
    public String getPosition() {
        return position;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Position that = (Position) o;
        return Objects.equals(position, that.position);
    }

    @Override
    public int hashCode() {
        return Objects.hash(position);
    }

    @Override
    public String toString() {
        return position;
    }
}