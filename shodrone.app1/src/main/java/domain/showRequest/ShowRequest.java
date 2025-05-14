package domain.showRequest;

import domain.costumer.Customer;
import domain.valueObjects.*;
import jakarta.persistence.*;

import java.util.Objects;

/**
 * Entity representing a show request.
 */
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

    // New figure fields
    @Column(nullable = false)
    private boolean hasNewFigure = false;

    @Column
    private Boolean figureExclusive;

    @Embedded
    private ExclusivityDuration exclusivityDuration;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "text", column = @Column(name = "new_figure_description"))
    })
    private Description newFigureDescription;

    @Column(nullable = false)
    private boolean hasProposal = false;

    /**
     * Default constructor for JPA.
     */
    protected ShowRequest() {
    }

    /**
     * Constructs a ShowRequest with required fields.
     *
     * @param customer       the customer
     * @param numberOfDrones number of drones
     * @param duration       duration
     * @param schedule       schedule
     * @param location       geolocation
     * @param description    description
     */
    public ShowRequest(Customer customer,
                       NumberOfDrones numberOfDrones,
                       Duration duration,
                       Schedule schedule,
                       Geolocation location,
                       Description description) {
        if (customer == null || numberOfDrones == null || duration == null ||
                schedule == null || location == null || description == null) {
            throw new IllegalArgumentException("ShowRequest requires all fields");
        }

        this.customer = customer;
        this.numberOfDrones = numberOfDrones;
        this.duration = duration;
        this.schedule = schedule;
        this.location = location;
        this.description = description;
        this.status = Status.NOT_SIMULATED;
        this.hasProposal = false;
    }

    /**
     * Gets the identity (ID) of the show request.
     *
     * @return the ID
     */
    public Long identity() {
        return id;
    }

    /**
     * Checks if the show request is editable (no proposal yet).
     *
     * @return true if editable
     */
    public boolean isEditable() {
        return !hasProposal;
    }

    /**
     * Marks that a proposal has been created for this show request.
     */
    public void markProposalCreated() {
        this.hasProposal = true;
    }

    public String getShowRequestIdentifier() {
        return showRequestIdentifier;
    }

    public void setShowRequestIdentifier(String showRequestIdentifier) {
        this.showRequestIdentifier = showRequestIdentifier;
    }

    public Customer getCustomer() {
        return customer;
    }

    public NumberOfDrones getNumberOfDrones() {
        return numberOfDrones;
    }

    public void setNumberOfDrones(NumberOfDrones numberOfDrones) {
        this.numberOfDrones = numberOfDrones;
    }

    public Duration getDuration() {
        return duration;
    }

    public void setDuration(Duration duration) {
        this.duration = duration;
    }

    public Schedule getSchedule() {
        return schedule;
    }

    public void setSchedule(Schedule schedule) {
        this.schedule = schedule;
    }

    public Geolocation getLocation() {
        return location;
    }

    public void setLocation(Geolocation location) {
        this.location = location;
    }

    public Description getDescription() {
        return description;
    }

    public void setDescription(Description description) {
        this.description = description;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public boolean isHasNewFigure() {
        return hasNewFigure;
    }

    public void setHasNewFigure(boolean hasNewFigure) {
        this.hasNewFigure = hasNewFigure;
    }

    public Boolean getFigureExclusive() {
        return figureExclusive;
    }

    public void setFigureExclusive(Boolean figureExclusive) {
        this.figureExclusive = figureExclusive;
    }

    public ExclusivityDuration getExclusivityDuration() {
        return exclusivityDuration;
    }

    public void setExclusivityDuration(ExclusivityDuration exclusivityDuration) {
        this.exclusivityDuration = exclusivityDuration;
    }

    public Description getNewFigureDescription() {
        return newFigureDescription;
    }

    public void setNewFigureDescription(Description newFigureDescription) {
        this.newFigureDescription = newFigureDescription;
    }

    public boolean hasProposal() {
        return hasProposal;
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