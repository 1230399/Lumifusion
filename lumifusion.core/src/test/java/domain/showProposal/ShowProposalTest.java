package domain.showProposal;

import domain.catalogue.CatalogCode;
import domain.catalogue.Figure;
import domain.catalogue.FigureType;
import domain.catalogue.Version;
import domain.costumer.*;
import domain.droneLanguage.DroneLanguage;
import domain.droneModel.*;
import domain.plugin.Plugin;
import domain.plugin.PluginType;
import domain.proposalTemplate.Document;
import domain.representative.Position;
import domain.representative.Representative;
import domain.showRequest.*;
import domain.valueObjects.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import utils.FileReader;
import utils.MecanograficCodeGenerator;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ShowProposalTest {

    private static Document template;
    private static Plugin plugin;
    private ShowProposalIdentifier identifier;
    private ShowRequest showRequest;
    private Customer customer;
    private NumberOfDrones numberOfDrones;
    private Schedule schedule;
    private Duration duration;
    private Price price;
    private Geolocation location;
    private Description description;
    private DroneModel droneModel;

    private static ShowProposal someValidProposal() {
        ShowProposalIdentifier id = new ShowProposalIdentifier(MecanograficCodeGenerator.generateUpcomingMecanograficCodeWithYear(1, 2025, "SR"));
        ShowRequestIdentifier reqId = new ShowRequestIdentifier(MecanograficCodeGenerator.generateUpcomingMecanograficCodeWithYear(1, LocalDate.now().getYear(), "SR"));
        Customer customer = new Customer(TypeCostumer.REGULAR, StatusCostumer.CREATED,
                new VatNumber("PT123456789"),
                new Address(new Street("Rua 1"), new City("Lisboa"), new Country("Portugal"), new ZipCode("1000-001")),
                new PhoneNumber("123456789"),
                new Name("John", "Doe"),
                new ArrayList<>(List.of(new Representative(new Name("José", "Torres"), new Position("Sentado"), new Email("jose@example.com"), new PhoneNumber("946000182")))));
        ShowRequest showRequest = new ShowRequest(reqId, customer,
                new NumberOfDrones(5), new Duration(60),
                new Schedule(LocalDate.now().plusDays(30), LocalTime.now()),
                new Geolocation(40.7128, -74.0060), null,
                new Description("Test show"), false, null);

        return new ShowProposal(id, showRequest,
                new NumberOfDrones(5),
                new Schedule(LocalDate.now().plusDays(30), LocalTime.now()),
                new Duration(60),
                new Price(1000.0),
                new Geolocation(40.7128, -74.0060), template, plugin);

    }

    private static Figure someValidFigure(String catalogCode) {
        return new Figure(
                new CatalogCode(catalogCode),
                new Version("v1.0"),
                FigureType.PUBLIC,
                new Description("Figura de Teste"),
                new Duration(30),
                new DSLCode("DSL-001"),
                new DSLVersion("1.0"),
                Collections.emptyList()
        );
    }

    @BeforeEach
    void setUp() throws IOException {
        // Criação correta dos objetos de domínio
        identifier = new ShowProposalIdentifier(MecanograficCodeGenerator.generateUpcomingMecanograficCodeWithYear(1, 2025, "SR"));
        Name customerName = new Name("John", "Doe");
        Email customerEmail = new Email("john@example.com", false);
        PhoneNumber customerPhone = new PhoneNumber("123456789");
        VatNumber vat = new VatNumber("PT123456789");
        Address address = new Address(new Street("Rua das Flores 123"), new City("Lisboa"), new Country("Portugal"), new ZipCode("1200-450"));
        List<Representative> reps = new ArrayList<>();
        ShowRequestIdentifier id = new ShowRequestIdentifier(MecanograficCodeGenerator.generateUpcomingMecanograficCodeWithYear(1, LocalDate.now().getYear(), "SR"));
        customer = new Customer(TypeCostumer.REGULAR, StatusCostumer.CREATED, vat, address, customerPhone, customerName, reps);

        description = new Description("Test show description");
        numberOfDrones = new NumberOfDrones(10);
        schedule = new Schedule(LocalDate.now().plusDays(30), LocalTime.now());
        duration = new Duration(60);
        price = new Price(1000.0);
        location = new Geolocation(40.7128, -74.0060); // New York coordinates

        String path = "../lumifusion.proposal/sample_DSL_ShowProposal1.txt";
        String pluginFile = "../lumifusion.proposal/ProposalLanguageS3.g4";

        String templateContent = FileReader.readCompleteFile(path);
        String pluginCode = FileReader.readCompleteFile(pluginFile);
        String grammarName = FileReader.readGrammarName(pluginFile);

        G4File file = new G4File(grammarName, pluginCode);

        template = new Document("template.pdf", templateContent, "desc", "EN", new Plugin());

        ModelName modelName = new ModelName("DJI Mini");
        Description droneDescription = new Description("Compact drone");
        List<WindToleranceLevel> windToleranceLevels = new ArrayList<>();
        windToleranceLevels.add(new WindToleranceLevel(249.0, 40.9));
        WindTolerance windTolerance = new WindTolerance(windToleranceLevels);
        DroneType droneType = new DroneType("name", "desc");
        DroneLanguage droneLanguage = new DroneLanguage("G4", "3.2", new Plugin());

        G4File pl = new G4File(FileReader.readGrammarName("../lumifusion.dsl/show/DSLSHOW.g4"), FileReader.readCompleteFile("../lumifusion.dsl/show/DSLSHOW.g4"));
        plugin = new Plugin(PluginType.SHOW_DSL, pl);

        // Create a sample DroneModel for testing
        droneModel = new DroneModel(modelName, droneDescription, windTolerance, droneType, droneLanguage);

        showRequest = new ShowRequest(id, customer, numberOfDrones, duration, schedule, location, null, description, false, null);
    }

    @Test
    void ensureValidShowProposalIsCreatedSuccessfully() {
        // Act
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);
        proposal.assignVideo(new Video("google.com"));
        // Assert
        assertEquals(showRequest, proposal.getShowRequest());
        assertEquals(customer, proposal.getShowRequest().getCustomer());
        assertEquals(numberOfDrones, proposal.getNumberOfDrones());
        assertEquals(schedule, proposal.getSchedule());
        assertEquals(duration, proposal.getDuration());
        assertEquals(location, proposal.getLocation());
        assertEquals(description, proposal.getShowRequest().getDescription());
        assertEquals(template, proposal.getTemplate());
        assertEquals(price.getPrice(), proposal.getPrice().getPrice());
        assertEquals(ProposalStatus.NOT_SIMULATED, proposal.getProposalStatus());
        assertNotNull(proposal.getVideo());
        assertTrue(proposal.getFigures().isEmpty());
        assertTrue(proposal.getDroneModelQuantities().isEmpty());
        assertNull(proposal.getRejectionReason());
        assertNull(proposal.getSimulationReport());
        assertNull(proposal.getGeneratedShowDSL());
    }

    @Test
    void ensureNullShowRequestThrowsIllegalArgumentException() {
        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new ShowProposal(identifier, null, numberOfDrones, schedule, duration, price, location, template, plugin)
        );

        assertTrue(exception.getMessage().contains("Proposal must include request, drones, schedule and template"));
    }

    @Test
    void ensureNullNumberOfDronesThrowsIllegalArgumentException() {
        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new ShowProposal(identifier, showRequest, null, schedule, duration, price, location, template, plugin)
        );

        assertTrue(exception.getMessage().contains("Proposal must include request, drones, schedule and template"));
    }

    @Test
    void ensureNullScheduleThrowsIllegalArgumentException() {
        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new ShowProposal(identifier, showRequest, numberOfDrones, null, duration, price, location, template, plugin)
        );

        assertTrue(exception.getMessage().contains("Proposal must include request, drones, schedule and template"));
    }

    @Test
    void ensureNullTemplateThrowsIllegalArgumentException() {
        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, null, plugin)
        );

        assertTrue(exception.getMessage().contains("Proposal must include request, drones, schedule and template"));
    }

    @Test
    void ensureAllNullRequiredParametersThrowIllegalArgumentException() {
        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new ShowProposal(identifier, null, null, null, duration, price, location, null, plugin)
        );

        assertTrue(exception.getMessage().contains("Proposal must include request, drones, schedule and template"));
    }

    @Test
    void ensureNullDroneModelThrowsIllegalArgumentException() {
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> proposal.addDroneModel(null)
        );
        assertTrue(exception.getMessage().contains("Model cannot be null and quantity must be > 0."));
    }

    @Test
    public void ensureShowProposalRequiresTemplate() {
        // Arrange
        ShowProposalIdentifier identifier = new ShowProposalIdentifier("SP-001");
        Customer customer = new Customer();
        NumberOfDrones numberOfDrones = new NumberOfDrones(10);
        Schedule schedule = new Schedule(java.time.LocalDate.now(), java.time.LocalTime.NOON);
        Duration duration = new Duration(60);
        Price price = new Price(500.0);
        Geolocation location = new Geolocation(41.0, -8.0);
        Plugin plugin = new Plugin();

        ShowRequest showRequest = new ShowRequest(
                new ShowRequestIdentifier("SR-001"),
                customer,
                numberOfDrones,
                duration,
                schedule,
                location,
                java.util.Collections.emptyList(),
                new Description("desc"),
                false,
                null
        );

        // Act & Assert: Should throw IllegalArgumentException because template is null
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, null, plugin)
        );

        assertTrue(exception.getMessage().contains("Proposal must include request, drones, schedule and template"));
    }
    @Test
    void ensureFigureCanBeAddedSuccessfully() {
        // Arrange
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);

        Figure figure = createValidFigure("FG-00000001", "Basic circle formation");
        List<AssociatedFigure> associatedFigures = new ArrayList<>();
        associatedFigures.add(new AssociatedFigure(droneModel, "LED", figure, 0));

        // Act
        proposal.addFigure(associatedFigures);

        // Assert
        assertEquals(1, proposal.getFigures().size());
        assertEquals(figure, proposal.getFigures().get(0));
        assertEquals(1, proposal.getTypeModelList().size());
    }

    @Test
    void ensureMultipleFiguresCanBeAddedToSamePosition() {
        // Arrange
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);

        Figure figure = createValidFigure("FG-00000001", "Multi-drone formation");

        List<AssociatedFigure> associatedFigures = new ArrayList<>();
        associatedFigures.add(new AssociatedFigure(droneModel, "LED", figure, 0));
        associatedFigures.add(new AssociatedFigure(droneModel, "Camera", figure, 0));
        associatedFigures.add(new AssociatedFigure(droneModel, "Speaker", figure, 0));

        // Act
        proposal.addFigure(associatedFigures);

        // Assert
        assertEquals(1, proposal.getFigures().size()); // Unique figures only
        assertEquals(3, proposal.getTypeModelList().size()); // All associations
    }

    @Test
    void ensureNullFigureThrowsIllegalArgumentException() {
        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new AssociatedFigure(droneModel, "LED", null, 0)
        );

        assertTrue(exception.getMessage().contains("Invalid figure."));
    }

    @Test
    void ensureNullDroneTypeModelListThrowsIllegalArgumentException() {
        // Arrange
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> proposal.addFigure(null)
        );

        assertTrue(exception.getMessage().contains("Association cannot be null."));
    }

    @Test
    void ensureEmptyDroneTypeModelListThrowsIllegalArgumentException() {
        // Arrange
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> proposal.addFigure(new ArrayList<>())
        );

        assertTrue(exception.getMessage().contains("Association cannot be null."));
    }

    @Test
    void ensureConsecutiveIdenticalFiguresThrowIllegalArgumentException() {
        // Arrange
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);

        Figure figure = createValidFigure("FG-00000001", "Basic circle formation");

        // Add first figure at position 0
        List<AssociatedFigure> firstAssociation = new ArrayList<>();
        firstAssociation.add(new AssociatedFigure(droneModel, "LED", figure, 0));
        proposal.addFigure(firstAssociation);

        // Try to add same figure at position 1 (consecutive)
        List<AssociatedFigure> secondAssociation = new ArrayList<>();
        secondAssociation.add(new AssociatedFigure(droneModel, "Camera", figure, 1));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> proposal.addFigure(secondAssociation)
        );

        assertTrue(exception.getMessage().contains("Cannot repeat same figure in consecutive positions."));
    }

    @Test
    void ensureConsecutiveIdenticalFiguresAtPositionMinusOneThrowsException() {
        // Arrange
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);

        Figure figure = createValidFigure("FG-00000001", "Circle formation");

        // Add figure at position 1
        List<AssociatedFigure> firstAssociation = new ArrayList<>();
        firstAssociation.add(new AssociatedFigure(droneModel, "LED", figure, 1));
        proposal.addFigure(firstAssociation);

        // Try to add same figure at position 0 (consecutive before)
        List<AssociatedFigure> secondAssociation = new ArrayList<>();
        secondAssociation.add(new AssociatedFigure(droneModel, "Camera", figure, 0));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> proposal.addFigure(secondAssociation)
        );

        assertTrue(exception.getMessage().contains("Cannot repeat same figure in consecutive positions."));
    }

    @Test
    void ensureDifferentFiguresCanBeAddedConsecutively() {
        // Arrange
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);

        Figure figure1 = createValidFigure("FG-00000001", "Basic circle formation");
        Figure figure2 = createValidFigure("FG-00000002", "Basic square formation");

        List<AssociatedFigure> droneTypeModels1 = new ArrayList<>();
        droneTypeModels1.add(new AssociatedFigure(droneModel, "LED", figure1, 0));

        List<AssociatedFigure> droneTypeModels2 = new ArrayList<>();
        droneTypeModels2.add(new AssociatedFigure(droneModel, "Camera", figure2, 1));

        // Act
        proposal.addFigure(droneTypeModels1);
        proposal.addFigure(droneTypeModels2);

        // Assert
        assertEquals(2, proposal.getFigures().size());
        assertEquals(figure1, proposal.getFigures().get(0));
        assertEquals(figure2, proposal.getFigures().get(1));
    }

    @Test
    void ensureSameFigureCanBeAddedAfterDifferentFigure() {
        // Arrange
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);

        Figure figure1 = createValidFigure("FG-00000001", "Basic circle formation");
        Figure figure2 = createValidFigure("FG-00000002", "Basic square formation");

        List<AssociatedFigure> droneTypeModels1 = new ArrayList<>();
        droneTypeModels1.add(new AssociatedFigure(droneModel, "LED", figure1, 0));

        List<AssociatedFigure> droneTypeModels2 = new ArrayList<>();
        droneTypeModels2.add(new AssociatedFigure(droneModel, "Camera", figure2, 1));

        List<AssociatedFigure> droneTypeModels3 = new ArrayList<>();
        droneTypeModels3.add(new AssociatedFigure(droneModel, "Speaker", figure1, 2));

        // Act
        proposal.addFigure(droneTypeModels1);
        proposal.addFigure(droneTypeModels2);
        proposal.addFigure(droneTypeModels3); // Same as first, but not consecutive

        // Assert
        assertEquals(3, proposal.getFigures().size());
        assertEquals(figure1, proposal.getFigures().get(0));
        assertEquals(figure2, proposal.getFigures().get(1));
        assertEquals(figure1, proposal.getFigures().get(2));
    }

    @Test
    void ensureSameFigureCanBeAddedWithGapBetweenPositions() {
        // Arrange
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);

        Figure figure1 = createValidFigure("FG-00000001", "Reusable formation");
        Figure figure2 = createValidFigure("FG-00000002", "Different formation");

        // Add figure1 at position 0
        proposal.addFigure(List.of(new AssociatedFigure(droneModel, "LED", figure1, 0)));

        // Add figure2 at position 1
        proposal.addFigure(List.of(new AssociatedFigure(droneModel, "Camera", figure2, 1)));

        // Add figure1 again at position 3 (gap at position 2)
        assertDoesNotThrow(() -> proposal.addFigure(List.of(new AssociatedFigure(droneModel, "Speaker", figure1, 3))));

        // Assert
        assertEquals(3, proposal.getFigures().size());
    }

    @Test
    void ensureStatusCanBeChangedSuccessfully() {
        // Arrange
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);
        assertEquals(ProposalStatus.NOT_SIMULATED, proposal.getProposalStatus());

        // Act
        proposal.simulateProposalApproved();

        // Assert
        assertEquals(ProposalStatus.SIMULATION_APPROVED, proposal.getProposalStatus());
    }

    @Test
    void ensureAllStatusTransitionsWork() {
        // Arrange
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);

        // Test all status transitions
        assertEquals(ProposalStatus.NOT_SIMULATED, proposal.getProposalStatus());

        proposal.simulateProposalApproved();
        assertEquals(ProposalStatus.SIMULATION_APPROVED, proposal.getProposalStatus());

        proposal.markAsSent();
        assertEquals(ProposalStatus.SENT, proposal.getProposalStatus());

        proposal.customerApproval();
        assertEquals(ProposalStatus.CUSTOMER_APPROVED, proposal.getProposalStatus());

        proposal.approveProposal();
        assertEquals(ProposalStatus.APPROVED, proposal.getProposalStatus());
    }

    @Test
    void ensureAlternativeStatusTransitionsWork() {
        // Arrange
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);

        // Test rejection paths
        proposal.simulateProposalRejected();
        assertEquals(ProposalStatus.SIMULATION_FAILED, proposal.getProposalStatus());

        // Reset to test other path
        proposal.markAsNotSimulated();
        assertEquals(ProposalStatus.NOT_SIMULATED, proposal.getProposalStatus());

        proposal.rejectProposal("Customer changed mind");
        assertEquals(ProposalStatus.NOT_APPROVED, proposal.getProposalStatus());
        assertEquals("Customer changed mind", proposal.getRejectionReason());
    }

    @Test
    void ensureChangingToNotSimulatedClearsSimulationReport() {
        // Arrange
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);
        SimulationReport report = new SimulationReport("Simulation successful");
        proposal.assignSimulationReport(report);
        assertNotNull(proposal.getSimulationReport());

        // Act
        proposal.markAsNotSimulated();

        // Assert
        assertNull(proposal.getSimulationReport());
        assertEquals(ProposalStatus.NOT_SIMULATED, proposal.getProposalStatus());
    }

    @Test
    void ensureVideoCanBeAssigned() {
        // Arrange
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);
        Video newVideo = new Video("example.com/new-video");

        // Act
        proposal.assignVideo(newVideo);

        // Assert
        assertEquals(newVideo, proposal.getVideo());
    }

    @Test
    void ensureSimulationReportCanBeAssigned() {
        // Arrange
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);
        SimulationReport report = new SimulationReport("Simulation completed successfully");

        // Act
        proposal.assignSimulationReport(report);

        // Assert
        assertEquals(report, proposal.getSimulationReport());
    }

    @Test
    void ensureDSLCodeCanBeUpdated() {
        // Arrange
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);
        DSLCode dslCode = new DSLCode("updated DSL code");

        // Act
        proposal.updateShowDSL(dslCode);

        // Assert
        assertEquals(dslCode, proposal.getGeneratedShowDSL());
    }


    @Test
    void ensureProposalCannotBeEditedWhenSent() {
        // Arrange
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);
        proposal.simulateProposalApproved();
        proposal.markAsSent();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> proposal.assignVideo(new Video("new-video")));
        assertThrows(IllegalArgumentException.class, () -> proposal.assignSimulationReport(new SimulationReport("report")));
        assertThrows(IllegalArgumentException.class, () -> proposal.updateShowDSL(new DSLCode("code")));
        assertThrows(IllegalArgumentException.class, () -> proposal.addDroneModel(List.of(new DroneModelQuantity(droneModel, 5))));
        assertThrows(IllegalArgumentException.class, () -> proposal.clearAllDroneModelQuantities());
        assertThrows(IllegalArgumentException.class, () -> proposal.addFigure(List.of(new AssociatedFigure(droneModel, "LED", createValidFigure("FG-12345678", "Test"), 0))));
    }

    @Test
    void ensureProposalCannotBeEditedWhenCustomerApproved() {
        // Arrange
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);
        proposal.customerApproval();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> proposal.addDroneModel(List.of(new DroneModelQuantity(droneModel, 5))));
        assertThrows(IllegalArgumentException.class, () -> proposal.addFigure(List.of(new AssociatedFigure(droneModel, "LED", createValidFigure("FG-12345678", "Test"), 0))));
    }

    @Test
    void ensureProposalCannotBeEditedWhenApproved() {
        // Arrange
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);
        proposal.approveProposal();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> proposal.addDroneModel(List.of(new DroneModelQuantity(droneModel, 5))));
        assertThrows(IllegalArgumentException.class, () -> proposal.addFigure(List.of(new AssociatedFigure(droneModel, "LED", createValidFigure("FG-12345678", "Test"), 0))));
    }

    @Test
    void ensureProposalCannotBeEditedWhenNotApproved() {
        // Arrange
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);
        proposal.rejectProposal("Not suitable");

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> proposal.addDroneModel(List.of(new DroneModelQuantity(droneModel, 5))));
        assertThrows(IllegalArgumentException.class, () -> proposal.addFigure(List.of(new AssociatedFigure(droneModel, "LED", createValidFigure("FG-12345678", "Test"), 0))));
    }

    @Test
    void ensureEditableOperationsWorkInEditableStates() {
        // Arrange
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);

        // Test editable states: NOT_SIMULATED, SIMULATION_APPROVED, SIMULATION_FAILED
        ProposalStatus[] editableStates = {
                ProposalStatus.NOT_SIMULATED,
                ProposalStatus.SIMULATION_APPROVED,
                ProposalStatus.SIMULATION_FAILED
        };

        for (ProposalStatus status : editableStates) {
            // Reset proposal state
            proposal.markAsNotSimulated(); // Reset to known editable state

            if (status == ProposalStatus.SIMULATION_APPROVED) {
                proposal.simulateProposalApproved();
            } else if (status == ProposalStatus.SIMULATION_FAILED) {
                proposal.simulateProposalRejected();
            }

            // Act & Assert - these should not throw exceptions
            assertDoesNotThrow(() -> proposal.assignVideo(new Video("www.video-" + status)));
            assertDoesNotThrow(() -> proposal.assignSimulationReport(new SimulationReport("report-" + status)));
            assertDoesNotThrow(() -> proposal.updateShowDSL(new DSLCode("code-" + status)));
        }
    }

    @Test
    void ensureFiguresListIsUnmodifiable() {
        // Arrange
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);

        Figure figure = createValidFigure("FG-00000001", "Basic circle formation");
        List<AssociatedFigure> associatedFigures = new ArrayList<>();
        associatedFigures.add(new AssociatedFigure(droneModel, "LED", figure, 0));

        proposal.addFigure(associatedFigures);

        // Act
        List<Figure> figures = proposal.getFigures();

        // Assert
        assertThrows(UnsupportedOperationException.class, () -> figures.add(createValidFigure("FG-00000002", "Basic square formation")));
        assertThrows(UnsupportedOperationException.class, () -> figures.remove(0));
        assertThrows(UnsupportedOperationException.class, () -> figures.clear());
    }

    @Test
    void ensureTypeModelListIsUnmodifiable() {
        // Arrange
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);

        Figure figure = createValidFigure("FG-00000001", "Basic circle formation");
        List<AssociatedFigure> associatedFigures = new ArrayList<>();
        associatedFigures.add(new AssociatedFigure(droneModel, "LED", figure, 0));

        proposal.addFigure(associatedFigures);

        // Act
        List<AssociatedFigure> typeModelList = proposal.getTypeModelList();

        // Assert
        assertThrows(UnsupportedOperationException.class, () -> typeModelList.add(new AssociatedFigure(droneModel, "Camera", figure, 1)));
        assertThrows(UnsupportedOperationException.class, () -> typeModelList.remove(0));
        assertThrows(UnsupportedOperationException.class, () -> typeModelList.clear());
    }

    @Test
    void ensureTwoProposalsWithSameIdAreEqual() {
        // Arrange
        ShowProposal proposal1 = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);
        ShowProposal proposal2 = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);

        // Act & Assert
        assertEquals(proposal1, proposal2);
        assertEquals(proposal1.hashCode(), proposal2.hashCode());
    }

    @Test
    void ensureTwoProposalsWithSameShowRequestAreEqual() {
        // Arrange
        ShowProposal proposal1 = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);
        ShowProposal proposal2 = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);

        // Act & Assert
        assertEquals(proposal1, proposal2);
        assertEquals(proposal1.hashCode(), proposal2.hashCode());
    }

    @Test
    void ensureProposalIsEqualToItself() {
        // Arrange
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);

        // Act & Assert
        assertEquals(proposal, proposal);
    }

    @Test
    void ensureProposalIsNotEqualToNull() {
        // Arrange
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);

        // Act & Assert
        assertNotEquals(proposal, null);
    }

    @Test
    void ensureProposalIsNotEqualToDifferentClass() {
        // Arrange
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);
        String otherObject = "Not a ShowProposal";

        // Act & Assert
        assertNotEquals(proposal, otherObject);
    }

    @Test
    void ensureGetDroneModelQuantityMapReturnsUnmodifiableMap() {
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);

        DroneModelQuantity d1 = new DroneModelQuantity(droneModel, 5);
        proposal.addDroneModel(List.of(d1));

        Map<DroneModel, Integer> map = proposal.getDroneModelQuantityMap();

        assertEquals(1, map.size());
        assertEquals(5, map.get(droneModel));

        // Map should be unmodifiable
        assertThrows(UnsupportedOperationException.class, () -> map.put(droneModel, 10));
        assertThrows(UnsupportedOperationException.class, () -> map.remove(droneModel));
        assertThrows(UnsupportedOperationException.class, () -> map.clear());
    }

    @Test
    void ensureGetDroneModelsReturnsCorrectList() {
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);

        DroneModelQuantity d1 = new DroneModelQuantity(droneModel, 5);
        proposal.addDroneModel(List.of(d1));

        List<DroneModel> models = proposal.getDroneModels();
        assertEquals(1, models.size());
        assertEquals(droneModel, models.get(0));
    }

    @Test
    void ensureMultipleDroneModelsCanBeAdded() {
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);

        // Create a mutable list instead of using List.of()
        List<WindToleranceLevel> windToleranceLevels2 = new ArrayList<>();
        windToleranceLevels2.add(new WindToleranceLevel(300.0, 50.0));

        DroneModel droneModel2 = new DroneModel(
                new ModelName("DJI Phantom"),
                new Description("Professional drone"),
                new WindTolerance(windToleranceLevels2), // Use mutable list
                new DroneType("professional", "heavy duty"),
                new DroneLanguage("G4", "3.2", new Plugin())
        );

        DroneModelQuantity d1 = new DroneModelQuantity(droneModel, 3);
        DroneModelQuantity d2 = new DroneModelQuantity(droneModel2, 7);

        proposal.addDroneModel(List.of(d1, d2));

        assertEquals(2, proposal.getDroneModelQuantities().size());
        assertEquals(2, proposal.getDroneModels().size());

        Map<DroneModel, Integer> map = proposal.getDroneModelQuantityMap();
        assertEquals(3, map.get(droneModel));
        assertEquals(7, map.get(droneModel2));
    }

    @Test
    void ensureAddDroneModelAddsEntries() {
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);

        DroneModelQuantity d1 = new DroneModelQuantity(droneModel, 3);
        proposal.addDroneModel(List.of(d1));

        List<DroneModelQuantity> quantities = proposal.getDroneModelQuantities();
        assertEquals(1, quantities.size());
        assertEquals(d1, quantities.get(0));
    }

    @Test
    void ensureAddDroneModelNullThrowsException() {
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> proposal.addDroneModel(null)
        );

        assertEquals("Model cannot be null and quantity must be > 0.", exception.getMessage());
    }

    @Test
    void ensureClearAllDroneModelQuantitiesEmptiesList() {
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);

        DroneModelQuantity d1 = new DroneModelQuantity(droneModel, 3);
        proposal.addDroneModel(List.of(d1));

        proposal.clearAllDroneModelQuantities();

        assertTrue(proposal.getDroneModelQuantities().isEmpty());
        assertTrue(proposal.getDroneModels().isEmpty());
        assertTrue(proposal.getDroneModelQuantityMap().isEmpty());
    }

    @Test
    void ensureGetDroneModelQuantitiesReturnsUnmodifiableList() {
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);

        DroneModelQuantity d1 = new DroneModelQuantity(droneModel, 3);
        proposal.addDroneModel(List.of(d1));

        List<DroneModelQuantity> quantities = proposal.getDroneModelQuantities();

        assertThrows(UnsupportedOperationException.class, () -> quantities.add(d1));
        assertThrows(UnsupportedOperationException.class, () -> quantities.remove(0));
        assertThrows(UnsupportedOperationException.class, () -> quantities.clear());
    }

    @Test
    void ensureMarkAsSentSetsStatus() {
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);
        proposal.simulateProposalApproved();
        proposal.markAsSent();

        assertEquals(ProposalStatus.SENT, proposal.getProposalStatus());
    }

    @Test
    void ensureCustomerApprovalSetsStatus() {
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);

        proposal.customerApproval();

        assertEquals(ProposalStatus.CUSTOMER_APPROVED, proposal.getProposalStatus());
    }

    @Test
    void ensureGetRejectionReasonReturnsCorrectValue() {
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);

        // Initially null
        assertNull(proposal.getRejectionReason());

        String reason = "Client rejected proposal";
        proposal.rejectProposal(reason);

        assertEquals(reason, proposal.getRejectionReason());
        assertEquals(ProposalStatus.NOT_APPROVED, proposal.getProposalStatus());
    }

    @Test
    void ensureGetShowProposalIdentifierReturnsCorrectIdentifier() {
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);

        assertEquals(identifier, proposal.getShowProposalIdentifier());
    }

    @Test
    void ensureGetFiguresHandlesDuplicatesCorrectly() {
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);

        Figure figure = createValidFigure("FG-00000001", "Formation");

        // Add same figure multiple times at same position with different drone types
        proposal.addFigure(List.of(new AssociatedFigure(droneModel, "LED", figure, 0)));
        proposal.addFigure(List.of(new AssociatedFigure(droneModel, "Camera", figure, 2)));

        List<Figure> figures = proposal.getFigures();
        assertEquals(2, figures.size()); // Should show figure twice (different positions)
        assertEquals(figure, figures.get(0));
        assertEquals(figure, figures.get(1));
    }

    @Test
    void ensureHashCodeConsistency() {
        // Arrange
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);

        // Act
        int hashCode1 = proposal.hashCode();
        int hashCode2 = proposal.hashCode();

        // Assert
        assertEquals(hashCode1, hashCode2);
    }

    // Helper method to create valid figures
    private Figure createValidFigure(String catalogCode, String description) {
        return new Figure(
                new CatalogCode(catalogCode),
                new Version("1.0"),
                FigureType.PUBLIC,
                new Description(description),
                new Duration(10),
                new DSLCode("code"),
                new DSLVersion("1.0"),
                Collections.emptyList()
        );
    }

    @Test
    void ensureGetPriceReturnsCorrectValueAndEquality() {
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);

        Price result = proposal.getPrice();
        assertEquals(price.getPrice(), result.getPrice());
    }

    @Test
    void ensureGetShowProposalIdentifierReturnsExpectedIdAndEquality() {
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);

        ShowProposalIdentifier result = proposal.getShowProposalIdentifier();
        assertEquals(identifier.getId(), result.getId());
    }

    @Test
    void ensureSimulationReportMethodsWorkWithProposal() {
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, plugin);
        SimulationReport report = new SimulationReport("http://simulation.report/url");

        proposal.assignSimulationReport(report);

        SimulationReport result = proposal.getSimulationReport();
        assertEquals(report.getUrl(), result.getUrl());
    }


    @Test
    void ensureProposalGoesToApprovedStatus() {
        // Arrange
        ShowProposal proposal = someValidProposal();

        // Act
        proposal.approveProposal();

        // Assert
        assertEquals(ProposalStatus.APPROVED, proposal.getProposalStatus());
    }

    @Test
    void ensureProposalCanBeRejectedWithReason() {
        // Arrange
        ShowProposal proposal = someValidProposal();

        // Act
        proposal.rejectProposal("Client not interested");

        // Assert
        assertEquals(ProposalStatus.NOT_APPROVED, proposal.getProposalStatus());
        assertEquals("Client not interested", proposal.getRejectionReason());
    }


    @Test
    void ensureCannotClearDroneModelsInApprovedState() {
        // Arrange
        ShowProposal proposal = someValidProposal();
        proposal.approveProposal();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, proposal::clearAllDroneModelQuantities);
    }

    @Test
    void ensureCannotAssignVideoInCustomerApprovedState() {
        // Arrange
        ShowProposal proposal = someValidProposal();
        proposal.customerApproval();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                proposal.assignVideo(new Video("http://some.url"))
        );
    }

    @Test
    void ensureCannotUpdateShowDSLInApprovedState() {
        // Arrange
        ShowProposal proposal = someValidProposal();
        proposal.approveProposal();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                proposal.updateShowDSL(new DSLCode("some code"))
        );
    }

    @Test
    void ensureCannotSendProposalWithoutSimulationPassed() {
        // Arrange
        ShowProposal proposal = someValidProposal();
        proposal.simulateProposalRejected();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, proposal::markAsSent
        );
    }

    @Test
    void ensureCannotAddFigureWithEmptyList() {
        // Arrange
        ShowProposal proposal = someValidProposal();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                proposal.addFigure(Collections.emptyList())
        );
    }

    @Test
    void ensureCannotAssociateSameFigureConsecutively() {
        // Arrange
        ShowProposal proposal = someValidProposal();
        Figure figure = someValidFigure("FG-00000001");

        // Adiciona figura na posição 0
        proposal.addFigure(List.of(new AssociatedFigure(droneModel, "LED", figure, 0)));

        // Act & Assert: tentar adicionar a mesma figura na posição 1 deve lançar exceção
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> proposal.addFigure(List.of(new AssociatedFigure(droneModel, "LED", figure, 1)))
        );

        assertTrue(ex.getMessage().contains("Cannot repeat same figure in consecutive positions."));
    }

}