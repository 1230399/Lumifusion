package domain.showProposal;

import domain.catalogue.Figure;
import domain.costumer.Customer;
import domain.droneModel.DroneModel;
import domain.droneModel.DroneType;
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

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DroneModelQuantity> droneModelQuantities;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AssociatedFigure> associatedFigures;

    @Embedded
    private Video video;

    @Embedded
    private SimulationReport simulationReport;

    // Referência ao template escolhido
    @ManyToOne(optional = false)
    private Document template;

    @Column
    private Price price;

    @Embedded
    private ShowDSL generatedShowDSL;

    @Embedded
    private ShowDSLVersion versionShow;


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
                        Document template, ShowDSLVersion version) {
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
        this.versionShow = version;
        this.video = new Video();
        this.price = price;
        this.status = ProposalStatus.NOT_SIMULATED;
        this.droneModelQuantities = new ArrayList<>();
        this.associatedFigures = new ArrayList<>();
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
        for (AssociatedFigure entry : associatedFigures) {
            if (map.containsKey(entry.getDroneModel())) {
                map.get(entry.getDroneModel()).add(entry.getType());
            } else {
                map.put(entry.getDroneModel(), new ArrayList<>(Collections.singletonList(entry.getType())));
            }
        }
        return Collections.unmodifiableMap(map);
    }

    /*public void addDroneModel(DroneModel model, int quantity) {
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
    }*/

    public void addDroneModel(List<DroneModelQuantity> association) {
        if (association == null) {
            throw new IllegalArgumentException("Model cannot be null and quantity must be > 0.");
        }
        droneModelQuantities.addAll(association);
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
     * Verifica se existe uma figura com o mesmo código de catálogo
     * posicionada imediatamente antes ou depois da posição fornecida.
     *
     * <p>Este método é utilizado para evitar a repetição de figuras
     * idênticas em posições consecutivas dentro da proposta de espetáculo.</p>
     *
     * @param centralPosition a posição central da figura a ser verificada
     * @param centralFigure   a figura cuja repetição consecutiva se deseja evitar
     * @return {@code true} se houver uma figura com o mesmo código imediatamente antes ou depois da posição fornecida;
     * {@code false} caso contrário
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

    public ShowDSL getGeneratedShowDSL() {
        return generatedShowDSL;
    }

    public ShowDSLVersion getVersionShow() {
        return versionShow;
    }

    public void updateShowDSL(ShowDSL showDSL) {
        this.generatedShowDSL = showDSL;
    }

    public void updateVersion(ShowDSLVersion v) {
        this.versionShow = v;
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