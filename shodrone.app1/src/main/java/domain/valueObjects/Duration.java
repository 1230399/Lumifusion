package domain.valueObjects;


import jakarta.persistence.Embeddable;

import java.util.Objects;

@Embeddable
public class Duration {
    private int seconds;

    protected Duration() {
    } // Construtor protegido para JPA

    public Duration(int seconds) {
        if (seconds <= 0) {
            throw new IllegalArgumentException("Duration must be positive");
        }
        if (seconds > 86400) { // 24 horas
            throw new IllegalArgumentException("Duration cannot exceed 24 hours");
        }
        this.seconds = seconds;
    }

    // Método de fábrica alternativo
    public static Duration fromMinutes(int minutes) {
        return new Duration(minutes * 60);
    }

    public int getSeconds() {
        return seconds;
    }

    public int getMinutes() {
        return seconds / 60;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Duration duration = (Duration) o;
        return seconds == duration.seconds;
    }

    @Override
    public int hashCode() {
        return Objects.hash(seconds);
    }

    @Override
    public String toString() {
        return String.format("%02d:%02d:%02d",
                seconds / 3600,
                (seconds % 3600) / 60,
                seconds % 60);
    }
}
