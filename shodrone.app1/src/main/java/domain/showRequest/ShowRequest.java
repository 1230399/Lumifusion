package domain.showRequest;

import domain.costumer.Customer;
import domain.valueObjects.Duration;
import domain.valueObjects.Geolocation;
import domain.valueObjects.NumberOfDrones;
import domain.valueObjects.RequestDescription;
import jakarta.persistence.*;

import java.util.List;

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

    @ElementCollection
    private List<String> figureSequence; // This stores the figures from the catalogue or custom figures

    private String exclusivity; // Stores customer exclusivity requirements

    private String status; // Show request status, e.g., "pending", "approved", etc.

    protected ShowRequest() {
    }

    public ShowRequest(Customer customer,
                       NumberOfDrones numberOfDrones,
                       Duration duration,
                       Schedule schedule,
                       Geolocation location,
                       RequestDescription description,
                       List<String> figureSequence,
                       String exclusivity) {
        if (customer == null || numberOfDrones == null || duration == null ||
                schedule == null || location == null || description == null)
            throw new IllegalArgumentException("ShowRequest requires all fields");

        this.customer = customer;
        this.numberOfDrones = numberOfDrones;
        this.duration = duration;
        this.schedule = schedule;
        this.location = location;
        this.description = description;
        this.figureSequence = figureSequence;
        this.exclusivity = exclusivity;
        this.status = "pending"; // Default status
    }

    public Long identity() {
        return id;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }

    public List<String> getFigureSequence() {
        return figureSequence;
    }

    public String getExclusivity() {
        return exclusivity;
    }
}
