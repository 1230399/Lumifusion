package domain.representative;

import jakarta.persistence.Embeddable;

@Embeddable
public class Position {
    private String position;

    public Position() {
    }

    public Position(String position) {
        this.position = position;
    }
}
