package domain.showRequest;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;

public class Schedule {

    private final LocalDate date;
    private final LocalTime time;

    public Schedule(LocalDate date, LocalTime time) {
        if (date == null || time == null)
            throw new IllegalArgumentException("Schedule requires both date and time");
        this.date = date;
        this.time = time;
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
