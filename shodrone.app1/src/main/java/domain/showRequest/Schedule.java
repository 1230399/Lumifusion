package domain.showRequest;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;

/**
 * Value object representing the schedule (date and time) of a show request.
 */
@Embeddable
public class Schedule {
    @Column
    private final LocalDate date;
    @Column
    private final LocalTime time;

    /**
     * Constructs a Schedule with date and time.
     *
     * @param date the date
     * @param time the time
     */
    public Schedule(LocalDate date, LocalTime time) {
        if (date == null || time == null)
            throw new IllegalArgumentException("Schedule requires both date and time");
        this.date = date;
        this.time = time;
    }

    /**
     * Default constructor for JPA.
     */
    public Schedule() {
        this.date = null;
        this.time = null;
    }

    /**
     * Gets the date.
     *
     * @return the date
     */
    public LocalDate getDate() {
        return date;
    }

    /**
     * Gets the time.
     *
     * @return the time
     */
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

    @Override
    public String toString() {
        return date + " " + time;
    }
}