package domain.showProposal;

import domain.catalogue.Figure;
import domain.costumer.Customer;
import domain.droneModel.DroneModel;
import domain.proposalTemplate.Document;
import domain.showRequest.Geolocation;
import domain.showRequest.NumberOfDrones;
import domain.showRequest.Schedule;
import domain.showRequest.ShowRequest;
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

    @ManyToMany
    private List<Figure> figures;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DroneModelQuantity> droneModelQuantities;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DroneTypeModel> droneTypeModels;

    @Embedded
    private Video video;

    @Embedded
    private SimulationReport simulationReport;

    // Referência ao template escolhido
    @ManyToOne(optional = false)
    private Document template;

    @Column
    private Price price;


    /**
     * Default constructor for JPA.
     */
    public ShowProposal() {
    }

    /**
     * Constructs a new Show Proposal based on a ShowRequest and required data.
     */
    public ShowProposal(ShowRequest showRequest,
                        NumberOfDrones numberOfDrones,
                        Schedule schedule, Duration duration, Price price, Geolocation location,
                        Document template) {
        if (showRequest == null || numberOfDrones == null || schedule == null || template == null) {
            throw new IllegalArgumentException("Proposal must include request, drones, schedule and template.");
        }

        this.showRequest = showRequest;
        this.customer = showRequest.getCustomer();
        this.numberOfDrones = numberOfDrones;
        this.duration = duration;
        this.schedule = schedule;
        this.location = location;
        this.description = showRequest.getDescription();
        this.template = template;
        this.video = new Video();
        this.price = price;
        this.status = ProposalStatus.NOT_SIMULATED;
        this.figures = new ArrayList<>();
        this.droneModelQuantities = new ArrayList<>();
        this.droneTypeModels = new ArrayList<>();
    }

    public Map<DroneModel, Integer> getDroneModelQuantityMap() {
        Map<DroneModel, Integer> map = new HashMap<>();
        for (DroneModelQuantity entry : droneModelQuantities) {
            map.put(entry.getDroneModel(), entry.getQuantity());
        }
        return Collections.unmodifiableMap(map);
    }

    public Map<DroneModel, List<String>> getTypeModelMap() {
        Map<DroneModel, List<String>> map = new HashMap<>();
        for (DroneTypeModel entry : droneTypeModels) {
            if (map.containsKey(entry.getDroneModel())) {
                map.get(entry.getDroneModel()).add(entry.getType());
            } else {
                map.put(entry.getDroneModel(), new ArrayList<>(Collections.singletonList(entry.getType())));
            }
        }
        return Collections.unmodifiableMap(map);
    }

    public void addDroneModel(DroneModel model, int quantity) {
        if (model == null || quantity <= 0) {
            throw new IllegalArgumentException("Model cannot be null and quantity must be > 0.");
        }

        for (DroneModelQuantity entry : droneModelQuantities) {
            if (entry.getDroneModel().equals(model)) {
                entry.setQuantity(quantity);
                return;
            }
        }

        droneModelQuantities.add(new DroneModelQuantity(model, quantity));
    }

    public void clearAllDroneModelQuantities() {
        this.droneModelQuantities.clear();
    }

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
     * @param figure the {@code Figure} to add
     * @throws IllegalArgumentException if the figure is {@code null} or if it is equal
     *                                  to the last figure in the list
     */
    public void addFigure(Figure figure, List<DroneTypeModel> droneTM) {
        if (figure == null) throw new IllegalArgumentException("Figure cannot be null.");
        if (!figures.isEmpty() && Objects.equals(figures.get(figures.size() - 1).getCatalogCode().getCcode(), figure.getCatalogCode().getCcode())) {
            throw new IllegalArgumentException("Cannot repeat same figure in consecutive positions.");
        }
        if (droneTM == null || droneTM.isEmpty()) {
            throw new IllegalArgumentException("DroneTypeModel cannot be null.");
        }
        droneTypeModels.addAll(droneTM);
        figures.add(figure);
    }

    public void changeStatus(ProposalStatus newStatus) {
        if (newStatus == null) throw new IllegalArgumentException("Status cannot be null.");
        if (ProposalStatus.NOT_SIMULATED == newStatus) {
            simulationReport = null;
        }
        status = newStatus;
    }

    public List<DroneModel> getDroneModels() {
        List<DroneModel> list = new ArrayList<>();
        for (DroneModelQuantity entry : droneModelQuantities) {
            list.add(entry.getDroneModel());
        }
        return list;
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

    public void approveProposal() {
        this.status = ProposalStatus.APPROVED;
    }

    public void rejectProposal() {
        this.status = ProposalStatus.NOT_APPROVED;
    }

    public void simulateProposalApproved() {
        this.status = ProposalStatus.SIMULATION_APPROVED;
    }

    public void simulateProposalRejected() {
        this.status = ProposalStatus.SIMULATION_FAILED;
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
        return Collections.unmodifiableList(figures);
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