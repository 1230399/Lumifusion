package domain.showRequest;

import domain.costumer.Customer;
import domain.valueObjects.Description;
import domain.valueObjects.Duration;
import domain.valueObjects.Geolocation;
import domain.valueObjects.NumberOfDrones;
import jakarta.persistence.*;

import java.util.List;
import java.util.Objects;

@Entity
public class ShowRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String showRequestIdentifier;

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
    private Description description;

    @Column
    @Enumerated(EnumType.STRING)
    private Status status;

    private boolean hasProposal = false;

    public boolean isEditable() {
        return !hasProposal;
    }

    public void markProposalCreated() {
        this.hasProposal = true;
    }

    protected ShowRequest() {
    }

    public ShowRequest(Customer customer,
                       NumberOfDrones numberOfDrones,
                       Duration duration,
                       Schedule schedule,
                       Geolocation location,
                       Description description) {
        if (customer == null || numberOfDrones == null || duration == null ||
                schedule == null || location == null || description == null)
            throw new IllegalArgumentException("ShowRequest requires all fields");

        this.customer = customer;
        this.numberOfDrones = numberOfDrones;
        this.duration = duration;
        this.schedule = schedule;
        this.location = location;
        this.description = description;
        this.status = Status.NOT_SIMULATED; // Default status
        this.hasProposal = false;
    }

    public Long identity() {
        return id;
    }

    public String getShowRequestIdentifier() {
        return showRequestIdentifier;
    }

    public void setShowRequestIdentifier(String showRequestIdentifier) {
        this.showRequestIdentifier = showRequestIdentifier;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public Status getStatus() {
        return status;
    }

    public boolean hasProposal() {
        return hasProposal;
    }

    public void setNumberOfDrones(NumberOfDrones drones) {
        this.numberOfDrones = drones;
    }

    public void setDuration(Duration duration) {
        this.duration = duration;
    }

    public void setDescription(Description description) {
        this.description = description;
    }

    public void setLocation(Geolocation location) {
        this.location = location;
    }

    public void setSchedule(Schedule schedule) {
        this.schedule = schedule;
    }

    // Métodos adicionais necessários para o mapper
    public Customer getCustomer() {
        return customer;
    }

    public NumberOfDrones getNumberOfDrones() {
        return numberOfDrones;
    }

    public Duration getDuration() {
        return duration;
    }

    public Schedule getSchedule() {
        return schedule;
    }

    public Geolocation getLocation() {
        return location;
    }

    public Description getDescription() {
        return description;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ShowRequest that = (ShowRequest) o;
        return Objects.equals(id, that.id) ||
                Objects.equals(showRequestIdentifier, that.showRequestIdentifier);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, showRequestIdentifier);
    }
}