package domain.showRequest;

import domain.catalogue.Figure;
import domain.costumer.Customer;
import domain.valueObjects.Description;
import domain.valueObjects.Duration;
import jakarta.persistence.*;

import java.util.List;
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

    @OneToMany(
            cascade = {CascadeType.MERGE},
            orphanRemoval = false
    )
    @JoinColumn(name = "showrequest_id")
    private List<Figure> figures;

    @Column(nullable = false)
    private Description description;

    @Column(nullable = false)
    private boolean hasNewFigure = false;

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

    /**
     * Constructs a new ShowRequest with all attributes.
     *
     * @param showRequestIdentifier Unique identifier for the show request
     * @param customer              The customer making the request
     * @param numberOfDrones        Number of drones required
     * @param duration              Duration of the show
     * @param schedule              Scheduled date and time
     * @param location              Location where the show will occur
     * @param description           General description of the show
     * @param hasNewFigure          Whether a new drone figure is requested
     * @param newFigureDescription  Description of the new figure
     */
    public ShowRequest(ShowRequestIdentifier showRequestIdentifier,
                       Customer customer,
                       NumberOfDrones numberOfDrones,
                       Duration duration,
                       Schedule schedule,
                       Geolocation location,
                       List<Figure> figures,
                       Description description,
                       boolean hasNewFigure,
                       Description newFigureDescription) {



            if (hasNewFigure && ( newFigureDescription == null || newFigureDescription.toString().trim().isEmpty())) {
                throw new IllegalArgumentException("New figure is selected, but description is missing.");
            }


        this.showRequestIdentifier = showRequestIdentifier;
        this.customer = customer;
        this.numberOfDrones = numberOfDrones;
        this.duration = duration;
        this.schedule = schedule;
        this.location = location;
        this.figures = figures;
        this.description = description;
        this.hasNewFigure = hasNewFigure;
        this.newFigureDescription = newFigureDescription;
    }


    public Long getId() {
        return id;
    }

    public ShowRequestIdentifier getShowRequestIdentifier() {
        return showRequestIdentifier;
    }

    public Customer getCustomer() {
        return customer;
    }

    public NumberOfDrones getNumberOfDrones() {
        return numberOfDrones;
    }

    public void editNumberOfDrones(NumberOfDrones numberOfDrones) {
        this.numberOfDrones = numberOfDrones;
    }

    public Duration getDuration() {
        return duration;
    }

    public void editDuration(Duration duration) {
        this.duration = duration;
    }

    public Schedule getSchedule() {
        return schedule;
    }

    public void editSchedule(Schedule schedule) {
        this.schedule = schedule;
    }

    public Geolocation getLocation() {
        return location;
    }

    public void editLocation(Geolocation location) {
        this.location = location;
    }

    public List<Figure> getFigures() {
        return figures;
    }

    public void setFigures(List<Figure> figures) {
        this.figures = figures;
    }

    public Description getDescription() {
        return description;
    }

    public void editDescription(Description description) {
        this.description = description;
    }

    public boolean isHasNewFigure() {
        return hasNewFigure;
    }

    public void setHasNewFigure(boolean hasNewFigure) {
        this.hasNewFigure = hasNewFigure;
    }

    public Description getNewFigureDescription() {
        return newFigureDescription;
    }

    public void editNewFigureDescription(Description newFigureDescription) {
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
