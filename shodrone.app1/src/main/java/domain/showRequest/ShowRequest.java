package domain.showRequest;

import domain.costumer.Customer;
import domain.valueObjects.Duration;
import domain.valueObjects.Geolocation;
import domain.valueObjects.NumberOfDrones;
import domain.valueObjects.RequestDescription;
import jakarta.persistence.*;

@Entity
public class ShowRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Customer customer;

    @Embedded
    private NumberOfDrones numberOfDrones;

    @Embedded
    private Duration duration;

    @Embedded
    private Schedule schedule;

    @Embedded
    private Geolocation location;

    @Embedded
    private RequestDescription description;

    protected ShowRequest() {
    }

    public ShowRequest(Customer customer,
                       NumberOfDrones numberOfDrones,
                       Duration duration,
                       Schedule schedule,
                       Geolocation location,
                       RequestDescription description) {
        if (customer == null || numberOfDrones == null || duration == null ||
                schedule == null || location == null || description == null)
            throw new IllegalArgumentException("ShowRequest requires all fields");

        this.customer = customer;
        this.numberOfDrones = numberOfDrones;
        this.duration = duration;
        this.schedule = schedule;
        this.location = location;
        this.description = description;
    }

    public Long identity() {
        return id;
    }
}

