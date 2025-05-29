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
     * Constructs a {@code Schedule} with the specified date and time.
     *
     * @param date the date of the schedule (must not be null)
     * @param time the time of the schedule (must not be null)
     * @throws IllegalArgumentException if either date or time is null
     */
    public Schedule(LocalDate date, LocalTime time) {
        if (date == null || time == null)
            throw new IllegalArgumentException("Schedule requires both date and time");
        this.date = date;
        this.time = time;
    }

    /**
     * Default constructor required by JPA.
     * Initializes date and time as {@code null}.
     */
    public Schedule() {
        this.date = null;
        this.time = null;
    }

    /**
     * Returns the date of the schedule.
     *
     * @return the scheduled date
     */
    public LocalDate getDate() {
        return date;
    }

    /**
     * Returns the time of the schedule.
     *
     * @return the scheduled time
     */
    public LocalTime getTime() {
        return time;
    }

    /**
     * Indicates whether some other object is "equal to" this one.
     * Two schedules are considered equal if they have the same date and time.
     *
     * @param o the object to compare with
     * @return true if this object is equal to the given object; false otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Schedule)) return false;
        Schedule schedule = (Schedule) o;
        return date.equals(schedule.date) && time.equals(schedule.time);
    }

    /**
     * Returns a hash code value for this object.
     *
     * @return a hash code based on the date and time
     */
    @Override
    public int hashCode() {
        return Objects.hash(date, time);
    }

    /**
     * Returns a string representation of the schedule in the format "YYYY-MM-DD HH:MM".
     *
     * @return a string representation of the schedule
     */
    @Override
    public String toString() {
        return date + " " + time;
    }
}