package domain.showProposal;

import domain.catalogue.Figure;
import domain.costumer.Customer;
import domain.droneModel.DroneModel;
import domain.proposalTemplate.Document;
import domain.showRequest.Geolocation;
import domain.showRequest.NumberOfDrones;
import domain.showRequest.Schedule;
import domain.showRequest.ShowRequest;
import domain.valueObjects.DSLCode;
import domain.valueObjects.DSLVersion;
import domain.valueObjects.Description;
import domain.valueObjects.Duration;
import jakarta.persistence.*;

import java.util.*;


/**
 * Entity representing a Show Proposal based on a customer's Show Request.
 */
@Entity
public class ShowProposal {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private ShowProposalIdentifier showProposalIdentifier;

    @ManyToOne(optional = false)
    private ShowRequest showRequest;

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

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProposalStatus status;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DroneModelQuantity> droneModelQuantities;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AssociatedFigure> associatedFigures;

    @Embedded
    private Video video;

    @Embedded
    private SimulationReport simulationReport;

    @ManyToOne(optional = false)
    private Document template;

    @Column(nullable = false)
    private Price price;

    @Embedded
    private DSLCode generatedShowDSL;

    @Embedded
    private DSLVersion versionShow;

    @Column
    private String rejectionReason;


    /**
     * Default constructor for JPA.
     */
    public ShowProposal() {
    }

    /**
     * Constructs a new Show Proposal based on a ShowRequest and required data.
     */
    public ShowProposal(ShowProposalIdentifier showProposalIdentifier, ShowRequest showRequest,
                        NumberOfDrones numberOfDrones,
                        Schedule schedule, Duration duration, Price price, Geolocation location,
                        Document template, DSLVersion version) {
        if (showRequest == null || numberOfDrones == null || schedule == null || template == null) {
            throw new IllegalArgumentException("Proposal must include request, drones, schedule and template.");
        }
        this.showProposalIdentifier = showProposalIdentifier;
        this.showRequest = showRequest;
        this.customer = showRequest.getCustomer();
        this.numberOfDrones = numberOfDrones;
        this.duration = duration;
        this.schedule = schedule;
        this.location = location;
        this.description = showRequest.getDescription();
        this.template = template;
        this.versionShow = version;
        this.video = new Video();
        this.price = price;
        this.status = ProposalStatus.NOT_SIMULATED;
        this.droneModelQuantities = new ArrayList<>();
        this.associatedFigures = new ArrayList<>();
        this.rejectionReason = null;
    }

    /**
     * Returns an unmodifiable map of drone models to their respective quantities.
     *
     * @return map of {@link DroneModel} to quantity
     */
    public Map<DroneModel, Integer> getDroneModelQuantityMap() {
        Map<DroneModel, Integer> map = new HashMap<>();
        for (DroneModelQuantity entry : droneModelQuantities) {
            map.put(entry.getDroneModel(), entry.getQuantity());
        }
        return Collections.unmodifiableMap(map);
    }

    /**
     * Returns an unmodifiable list of {@link AssociatedFigure} representing the figures associated with this proposal.
     *
     * @return list of associated figures
     */
    public List<AssociatedFigure> getTypeModelList() {
        return Collections.unmodifiableList(associatedFigures);
    }

    /**
     * Adds a list of {@link DroneModelQuantity} associations to the proposal.
     *
     * @param association list of drone model quantities to add (cannot be null)
     * @throws IllegalArgumentException if the association is null
     */
    public void addDroneModel(List<DroneModelQuantity> association) {
        if (association == null) {
            throw new IllegalArgumentException("Model cannot be null and quantity must be > 0.");
        }
        droneModelQuantities.addAll(association);
    }


    /**
     * Clears all drone model quantities associated with the proposal.
     */
    public void clearAllDroneModelQuantities() {
        this.droneModelQuantities.clear();
    }

    /**
     * Returns an unmodifiable list of {@link DroneModelQuantity} entries associated with this proposal.
     *
     * @return list of drone model quantities
     */
    public List<DroneModelQuantity> getDroneModelQuantities() {
        return Collections.unmodifiableList(droneModelQuantities);
    }


    /**
     * Adds a {@link Figure} to the list of figures.
     * <p>
     * This method enforces two validation rules:
     * <ul>
     *   <li>The provided figure must not be {@code null}.</li>
     *   <li>The figure must not be equal to the last figure in the list,
     *       preventing consecutive repetitions.</li>
     * </ul>
     *
     * @param association the {@code Figure and @code DroneModel} association
     * @throws IllegalArgumentException if the figure is {@code null} or if it is equal
     *                                  to the last figure in the list
     */
    public void addFigure(List<AssociatedFigure> association) {
        if (association == null || association.isEmpty()) {
            throw new IllegalArgumentException("Association cannot be null.");
        }
        if (consecutiveFiguresExist(association.get(0).getIndexPosition(), association.get(0).getFigure())) {
            throw new IllegalArgumentException("Cannot repeat same figure in consecutive positions.");
        }
        associatedFigures.addAll(association);
    }

    /**
     * Checks if a figure with the same catalog code exists immediately before or after a given position.
     * Used to prevent consecutive repetition of the same figure.
     *
     * @param centralPosition position to check around
     * @param centralFigure   figure to check for repetition
     * @return {@code true} if repeated consecutively; {@code false} otherwise
     */
    private boolean consecutiveFiguresExist(int centralPosition, Figure centralFigure) {
        String targetCode = centralFigure.getCatalogCode().getCcode();

        for (AssociatedFigure entry : associatedFigures) {
            int pos = entry.getIndexPosition();
            if ((pos == centralPosition - 1 || pos == centralPosition + 1) &&
                    Objects.equals(entry.getFigure().getCatalogCode().getCcode(), targetCode)) {
                return true;
            }
        }
        return false;
    }

    public List<DroneModel> getDroneModels() {
        List<DroneModel> list = new ArrayList<>();
        for (DroneModelQuantity entry : droneModelQuantities) {
            list.add(entry.getDroneModel());
        }
        return list;
    }

    public void approveProposal() {
        this.status = ProposalStatus.APPROVED;
    }

    public void rejectProposal(String reason) {
        this.status = ProposalStatus.NOT_APPROVED;
        this.rejectionReason = reason;
    }

    public void simulateProposalApproved() {
        this.status = ProposalStatus.SIMULATION_APPROVED;
    }

    public void markAsNotSimulated() {
        this.status = ProposalStatus.NOT_SIMULATED;
        this.simulationReport = null;
    }

    public void markAsSent() {
        this.status = ProposalStatus.SENT;
    }

    public void customerApproval() {
        this.status = ProposalStatus.CUSTOMER_APPROVED;
    }

    public void simulateProposalRejected() {
        this.status = ProposalStatus.SIMULATION_FAILED;
    }

    public void updateVideoUrl(String videoUrl) {
        this.video = new Video(videoUrl);
    }

    public void assignVideo(Video video) {
        this.video = video;
    }

    public void assignSimulationReport(SimulationReport report) {
        this.simulationReport = report;
    }

    public void updateShowDSL(DSLCode showDSL) {
        this.generatedShowDSL = showDSL;
    }

    public void updateVersion(DSLVersion v) {
        this.versionShow = v;
    }

    public Long getId() {
        return id;
    }

    public ShowRequest getShowRequest() {
        return showRequest;
    }

    public NumberOfDrones getNumberOfDrones() {
        return numberOfDrones;
    }

    public Schedule getSchedule() {
        return schedule;
    }

    public ProposalStatus getProposalStatus() {
        return status;
    }

    public List<Figure> getFigures() {
        List<Figure> result = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (AssociatedFigure entry : associatedFigures) {
            Figure figure = entry.getFigure();
            String key = figure.getCatalogCode() + "@" + entry.getIndexPosition();

            if (seen.add(key)) {
                result.add(figure);
            }
        }
        return Collections.unmodifiableList(result);
    }

    public Video getVideo() {
        return video;
    }

    public SimulationReport getSimulationReport() {
        return simulationReport;
    }

    public Document getTemplate() {
        return template;
    }

    public double getPrice() {
        return price.getPrice();
    }

    public Duration getDuration() {
        return duration;
    }

    public Geolocation getLocation() {
        return location;
    }

    public DSLCode getGeneratedShowDSL() {
        return generatedShowDSL;
    }

    public DSLVersion getVersionShow() {
        return versionShow;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public ShowProposalIdentifier getShowProposalIdentifier() {
        return showProposalIdentifier;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ShowProposal that)) return false;
        return Objects.equals(id, that.id) || Objects.equals(showRequest, that.showRequest);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, showRequest);
    }
}