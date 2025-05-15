package domain.showRequest;

import domain.costumer.Customer;
import domain.costumer.StatusCostumer;
import domain.costumer.VatNumber;
import domain.valueObjects.*;
import jakarta.persistence.*;
import repository.CustomerRepository;
import repository.ShowRequestRepository;

import java.util.Objects;

/**
 * Entity representing a show request.
 */
@Entity
public class ShowRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private ShowRequestIdentifier showRequestIdentifier;

    @ManyToOne(optional = false)
    private Customer customer;

    @Column(nullable = false)
    private NumberOfDrones numberOfDrones;

    @Column(nullable = false)
    private Duration duration;

    @Column(nullable = false)
    private Schedule schedule;

    @Column(nullable = false)
    private Geolocation location;

    @Column(nullable = false)
    private Description description;

    @Column
    @Enumerated(EnumType.STRING)
    private Status status;

    // New figure fields
    @Column(nullable = false)
    private boolean hasNewFigure = false;

    @Column
    private Boolean figureExclusive;

    @Column
    private ExclusivityDuration exclusivityDuration;

    @Column
    @AttributeOverrides({
            @AttributeOverride(name = "text", column = @Column(name = "new_figure_description"))
    })
    private Description newFigureDescription;


    /**
     * Default constructor for JPA.
     */
    public ShowRequest() {
    }


    public ShowRequest(ShowRequestIdentifier showRequestIdentifier,
                       Customer customer,
                       NumberOfDrones numberOfDrones,
                       Duration duration,
                       Schedule schedule,
                       Geolocation location,
                       Description description,
                       boolean hasNewFigure,
                       Boolean figureExclusive,
                       ExclusivityDuration exclusivityDuration,
                       Description newFigureDescription) {

        if (!hasNewFigure) {
            if (figureExclusive != null && figureExclusive) {
                throw new IllegalArgumentException("Figure exclusivity cannot be set when no new figure exists.");
            }
            if (exclusivityDuration != null || newFigureDescription != null) {
                throw new IllegalArgumentException("Exclusivity duration and new figure description must be null when hasNewFigure is false.");
            }
        } else {
            if (newFigureDescription == null || newFigureDescription.toString().trim().isEmpty()) {
                throw new IllegalArgumentException("New figure is selected, but description is missing.");
            }
            if (figureExclusive != null && figureExclusive && exclusivityDuration == null) {
                throw new IllegalArgumentException("Figure is exclusive but exclusivity duration is missing.");
            }
        }


        this.showRequestIdentifier = showRequestIdentifier;
        this.customer = customer;
        this.numberOfDrones = numberOfDrones;
        this.duration = duration;
        this.schedule = schedule;
        this.location = location;
        this.description = description;
        this.hasNewFigure = hasNewFigure;
        this.figureExclusive = figureExclusive;
        this.exclusivityDuration = exclusivityDuration;
        this.newFigureDescription = newFigureDescription;
        this.status = Status.NOT_SIMULATED;
    }

    /**
     * Factory method to create a ShowRequest from a VAT number.
     *
     * @param vatNumber The VAT number of the customer
     * @param customerRepository Repository to fetch the customer
     * @param numberOfDrones Number of drones
     * @param duration Duration of the show
     * @param schedule Schedule of the show
     * @param location Location of the show
     * @param description Description of the show
     * @param hasNewFigure Whether there's a new figure
     * @param figureExclusive If the figure is exclusive
     * @param exclusivityDuration Duration of exclusivity
     * @param newFigureDescription Description of the new figure
     * @return A valid ShowRequest instance
     */
    public static ShowRequest createShowRequest(
            VatNumber vatNumber,
            CustomerRepository customerRepository,
            ShowRequestRepository showRequestRepository,
            NumberOfDrones numberOfDrones,
            Duration duration,
            Schedule schedule,
            Geolocation location,
            Description description,
            boolean hasNewFigure,
            Boolean figureExclusive,
            ExclusivityDuration exclusivityDuration,
            Description newFigureDescription) {

        Customer customer = customerRepository.findByVatNumber(vatNumber.toString());
        if (customer == null)
            throw new IllegalArgumentException("Customer with VAT " + vatNumber + " not found");

        if (customer.getStatus() != StatusCostumer.CREATED) {
            throw new IllegalStateException("Customer is not in CREATED status");
        }

        int currentYear = java.time.Year.now().getValue();
        int orderNumber = showRequestRepository.getNextOrderNumberForYear(currentYear);

        ShowRequestIdentifier id = ShowRequestIdentifier.generateCustomIdentifier(orderNumber, currentYear);

        return new ShowRequest(
                id,
                customer,
                numberOfDrones,
                duration,
                schedule,
                location,
                description,
                hasNewFigure,
                figureExclusive,
                exclusivityDuration,
                newFigureDescription
        );
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ShowRequestIdentifier getShowRequestIdentifier() {
        return showRequestIdentifier;
    }

    public void setShowRequestIdentifier(ShowRequestIdentifier showRequestIdentifier) {
        this.showRequestIdentifier = showRequestIdentifier;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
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
