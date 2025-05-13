package domain.showRequest;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;

@Embeddable
public class Schedule {
    @Column
    private final LocalDate date;
    @Column
    private final LocalTime time;

    public Schedule(LocalDate date, LocalTime time) {
        if (date == null || time == null)
            throw new IllegalArgumentException("Schedule requires both date and time");
        this.date = date;
        this.time = time;
    }

    public Schedule() {
        this.date = null;
        this.time = null;
    }

    // Adicionando getters para acessar a data e hora
    public LocalDate getDate() {
        return date;
    }

    public LocalTime getTime() {
        return time;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Schedule)) return false;
        Schedule schedule = (Schedule) o;
        return date.equals(schedule.date) && time.equals(schedule.time);
    }

    @Override
    public int hashCode() {
        return Objects.hash(date, time);
    }
}