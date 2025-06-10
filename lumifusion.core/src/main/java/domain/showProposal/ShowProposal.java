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
        if (status == ProposalStatus.SENT || status == ProposalStatus.CUSTOMER_APPROVED || status == ProposalStatus.APPROVED || status == ProposalStatus.NOT_APPROVED) {
            throw new IllegalArgumentException("Proposal not editable.");
        }
        if (association == null) {
            throw new IllegalArgumentException("Model cannot be null and quantity must be > 0.");
        }
        droneModelQuantities.addAll(association);
    }


    /**
     * Clears all drone model quantities associated with the proposal.
     */
    public void clearAllDroneModelQuantities() {
        if (status == ProposalStatus.SENT || status == ProposalStatus.CUSTOMER_APPROVED || status == ProposalStatus.APPROVED || status == ProposalStatus.NOT_APPROVED) {
            throw new IllegalArgumentException("Proposal not editable.");
        }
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
     * This method enforces the following validation rules:
     * <ul>
     *   <li>The proposal must be in an editable state (not SENT, CUSTOMER_APPROVED, APPROVED, or NOT_APPROVED)</li>
     *   <li>The provided list of associations cannot be null or empty</li>
     *   <li>The figures cannot be placed consecutively if they have the same catalog code</li>
     * </ul>
     *
     * @param association the list of {@link AssociatedFigure} objects to add
     * @throws IllegalArgumentException if:
     *                                  <ul>
     *                                    <li>The proposal is in a non-editable state</li>
     *                                    <li>The association list is null or empty</li>
     *                                    <li>A figure would be placed consecutively to an identical figure (same catalog code)</li>
     *                                  </ul>
     */
    public void addFigure(List<AssociatedFigure> association) {
        if (status == ProposalStatus.SENT || status == ProposalStatus.CUSTOMER_APPROVED || status == ProposalStatus.APPROVED || status == ProposalStatus.NOT_APPROVED) {
            throw new IllegalArgumentException("Proposal not editable.");
        }
        if (association == null || association.isEmpty()) {
            throw new IllegalArgumentException("Association cannot be null.");
        }
        if (consecutiveFiguresExist(association.get(0).getIndexPosition(), association.get(0).getFigure())) {
            throw new IllegalArgumentException("Cannot repeat same figure in consecutive positions.");
        }
        associatedFigures.addAll(association);
    }

    /**
     * Checks if a figure would create consecutive repetitions at the given position.
     * A repetition occurs when the same figure (determined by catalog code) is placed
     * immediately before or after the specified position.
     *
     * @param centralPosition the position to check for adjacent figures
     * @param centralFigure   the figure to compare against adjacent positions
     * @return true if the same figure exists in adjacent positions, false otherwise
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

    /**
     * Returns a list of all drone models used in this proposal.
     *
     * @return list of {@link DroneModel} objects
     */
    public List<DroneModel> getDroneModels() {
        List<DroneModel> list = new ArrayList<>();
        for (DroneModelQuantity entry : droneModelQuantities) {
            list.add(entry.getDroneModel());
        }
        return list;
    }

    /**
     * Marks the proposal as approved by changing its status.
     */
    public void approveProposal() {
        this.status = ProposalStatus.APPROVED;
    }

    /**
     * Marks the proposal as not approved and records the rejection reason.
     *
     * @param reason the reason for rejection
     */
    public void rejectProposal(String reason) {
        this.status = ProposalStatus.NOT_APPROVED;
        this.rejectionReason = reason;
    }

    /**
     * Marks the proposal as simulation approved by changing its status.
     */
    public void simulateProposalApproved() {
        this.status = ProposalStatus.SIMULATION_APPROVED;
    }

    /**
     * Resets the proposal to not simulated state and clears simulation report.
     */
    public void markAsNotSimulated() {
        this.status = ProposalStatus.NOT_SIMULATED;
        this.simulationReport = null;
    }

    /**
     * Marks the proposal as sent to customer by changing its status.
     */
    public void markAsSent() {
        this.status = ProposalStatus.SENT;
    }

    /**
     * Marks the proposal as approved by the customer.
     */
    public void customerApproval() {
        this.status = ProposalStatus.CUSTOMER_APPROVED;
    }

    /**
     * Marks the proposal's simulation as failed by changing its status.
     */
    public void simulateProposalRejected() {
        this.status = ProposalStatus.SIMULATION_FAILED;
    }

    /**
     * Updates the proposal's video URL if the proposal is in an editable state.
     *
     * @param videoUrl the URL of the video to set
     * @throws IllegalArgumentException if the proposal is not in an editable state
     */
    public void updateVideoUrl(String videoUrl) {
        if (status == ProposalStatus.SENT || status == ProposalStatus.CUSTOMER_APPROVED || status == ProposalStatus.APPROVED || status == ProposalStatus.NOT_APPROVED) {
            throw new IllegalArgumentException("Proposal not editable.");
        }
        this.video = new Video(videoUrl);
    }

    /**
     * Assigns a video object to the proposal if it is in an editable state.
     *
     * @param video the {@link Video} object to assign
     * @throws IllegalArgumentException if the proposal is not in an editable state
     */
    public void assignVideo(Video video) {
        if (status == ProposalStatus.SENT || status == ProposalStatus.CUSTOMER_APPROVED || status == ProposalStatus.APPROVED || status == ProposalStatus.NOT_APPROVED) {
            throw new IllegalArgumentException("Proposal not editable.");
        }
        this.video = video;
    }

    /**
     * Assigns a simulation report to the proposal if it is in an editable state.
     *
     * @param report the {@link SimulationReport} to assign
     * @throws IllegalArgumentException if the proposal is not in an editable state
     */
    public void assignSimulationReport(SimulationReport report) {
        if (status == ProposalStatus.SENT || status == ProposalStatus.CUSTOMER_APPROVED || status == ProposalStatus.APPROVED || status == ProposalStatus.NOT_APPROVED) {
            throw new IllegalArgumentException("Proposal not editable.");
        }
        this.simulationReport = report;
    }

    /**
     * Updates the show's DSL code if the proposal is in an editable state.
     *
     * @param showDSL the new {@link DSLCode} to set
     * @throws IllegalArgumentException if the proposal is not in an editable state
     */
    public void updateShowDSL(DSLCode showDSL) {
        if (status == ProposalStatus.SENT || status == ProposalStatus.CUSTOMER_APPROVED || status == ProposalStatus.APPROVED || status == ProposalStatus.NOT_APPROVED) {
            throw new IllegalArgumentException("Proposal not editable.");
        }
        this.generatedShowDSL = showDSL;
    }

    /**
     * Updates the show's DSL version if the proposal is in an editable state.
     *
     * @param v the new {@link DSLVersion} to set
     * @throws IllegalArgumentException if the proposal is not in an editable state
     */
    public void updateVersion(DSLVersion v) {
        if (status == ProposalStatus.SENT || status == ProposalStatus.CUSTOMER_APPROVED || status == ProposalStatus.APPROVED || status == ProposalStatus.NOT_APPROVED) {
            throw new IllegalArgumentException("Proposal not editable.");
        }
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

    public Customer getCustomer() {
        return customer;
    }

    public Description getDescription() {
        return description;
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