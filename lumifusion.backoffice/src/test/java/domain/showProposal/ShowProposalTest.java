package domain.showProposal;

import domain.catalogue.CatalogCode;
import domain.catalogue.Figure;
import domain.catalogue.FigureType;
import domain.catalogue.Version;
import domain.costumer.*;
import domain.droneLanguage.DroneLanguage;
import domain.droneModel.*;
import domain.figureCategory.Category;
import domain.proposalTemplate.Document;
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

    private ShowProposalIdentifier identifier;
    private ShowRequest showRequest;
    private Customer customer;
    private NumberOfDrones numberOfDrones;
    private Schedule schedule;
    private Duration duration;
    private Price price;
    private Geolocation location;
    private Document template;
    private Description description;
    private DroneModel droneModel;

    @BeforeEach
    void setUp() throws IOException {
        // Arrange common test data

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


        template = new Document("template.pdf", templateContent, "desc", "EN", file);

        ModelName modelName = new ModelName("DJI Mini");
        Description droneDescription = new Description("Compact drone");
        List<WindToleranceLevel> windToleranceLevels = new ArrayList<>();
        windToleranceLevels.add(new WindToleranceLevel(249.0, 40.9));
        WindTolerance windTolerance = new WindTolerance(windToleranceLevels);
        DroneType droneType = new DroneType("name", "desc"); // Assuming this enum exists
        DroneLanguage droneLanguage = new DroneLanguage("G4", "3.2", new G4File()); // Assuming this enum exists

        // Create a sample DroneModel for testing
        droneModel = new DroneModel(modelName, droneDescription, windTolerance, droneType, droneLanguage);

        showRequest = new ShowRequest(id, customer, numberOfDrones, duration, schedule, location, null, description, false, null);
    }

    @Test
    void ensureValidShowProposalIsCreatedSuccessfully() {
        // Act
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, new DSLVersion("1.1.1"));

        // Assert
        assertEquals(showRequest, proposal.getShowRequest());
        assertEquals(customer, proposal.getShowRequest().getCustomer());
        assertEquals(numberOfDrones, proposal.getNumberOfDrones());
        assertEquals(schedule, proposal.getSchedule());
        assertEquals(duration, proposal.getDuration());
        assertEquals(location, proposal.getLocation());
        assertEquals(description, proposal.getShowRequest().getDescription());
        assertEquals(template, proposal.getTemplate());
        assertEquals(price.getPrice(), proposal.getPrice());
        assertEquals(ProposalStatus.NOT_SIMULATED, proposal.getProposalStatus());
        assertNotNull(proposal.getVideo());
        assertTrue(proposal.getFigures().isEmpty());
        assertTrue(proposal.getDroneModelQuantities().isEmpty());
    }

    @Test
    void ensureNullShowRequestThrowsIllegalArgumentException() {
        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new ShowProposal(identifier, null, numberOfDrones, schedule, duration, price, location, template, new DSLVersion("1.1.1"))
        );

        assertTrue(exception.getMessage().contains("Proposal must include request, drones, schedule and template"));
    }

    @Test
    void ensureNullNumberOfDronesThrowsIllegalArgumentException() {
        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new ShowProposal(identifier, showRequest, null, schedule, duration, price, location, template, new DSLVersion("1.1.1"))
        );

        assertTrue(exception.getMessage().contains("Proposal must include request, drones, schedule and template"));
    }

    @Test
    void ensureNullScheduleThrowsIllegalArgumentException() {
        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new ShowProposal(identifier, showRequest, numberOfDrones, null, duration, price, location, template, new DSLVersion("1.1.1"))
        );

        assertTrue(exception.getMessage().contains("Proposal must include request, drones, schedule and template"));
    }

    @Test
    void ensureNullTemplateThrowsIllegalArgumentException() {
        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, null, new DSLVersion("1.1.1"))
        );

        assertTrue(exception.getMessage().contains("Proposal must include request, drones, schedule and template"));
    }

    @Test
    void ensureNullDroneModelThrowsIllegalArgumentException() {

        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, new DSLVersion("1.1.1"));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> proposal.addDroneModel(null) // null model
        );
        assertTrue(exception.getMessage().contains("Model cannot be null and quantity must be > 0."));
    }

    @Test
    void ensureFigureCanBeAddedSuccessfully() {
        // Arrange
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, new DSLVersion("1.1.1"));

        // Criação correta da Figure
        CatalogCode catalogCode = new CatalogCode("FG-00000001");
        Version version = new Version("1.0");
        FigureType type = FigureType.PUBLIC;
        Description desc = new Description("Basic circle formation");
        Duration dur = new Duration(10);
        DSLCode dslCode = new DSLCode("code");
        DSLVersion dslVersion = new DSLVersion("1.0");
        List<Category> categories = Collections.emptyList();
        Figure figure = new Figure(catalogCode, version, type, desc, dur, dslCode, dslVersion, categories);

        // Create DroneTypeModel list
        List<AssociatedFigure> associatedFigures = new ArrayList<>();
        associatedFigures.add(new AssociatedFigure(droneModel, "LED", figure, 0));

        // Act
        proposal.addFigure(associatedFigures);

        // Assert
        assertEquals(1, proposal.getFigures().size());
        assertEquals(figure, proposal.getFigures().get(0));
    }

    @Test
    void ensureNullFigureThrowsIllegalArgumentException() {
        // Arrange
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
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, new DSLVersion("1.1.1"));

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
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, new DSLVersion("1.1.1"));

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
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, new DSLVersion("1.1.1"));

        // Criação correta da Figure
        CatalogCode catalogCode = new CatalogCode("FG-00000001");
        Version version = new Version("1.0");
        FigureType type = FigureType.PUBLIC;
        Description desc = new Description("Basic circle formation");
        Duration dur = new Duration(10);
        DSLCode dslCode = new DSLCode("code");
        DSLVersion dslVersion = new DSLVersion("1.0");
        List<Category> categories = Collections.emptyList();
        Figure figure = new Figure(catalogCode, version, type, desc, dur, dslCode, dslVersion, categories);

        // Create DroneTypeModel list
        List<AssociatedFigure> associatedFigures = new ArrayList<>();
        associatedFigures.add(new AssociatedFigure(droneModel, "LED", figure, 0));
        associatedFigures.add(new AssociatedFigure(droneModel, "LED", figure, 1));

        proposal.addFigure(associatedFigures);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> proposal.addFigure(associatedFigures)
        );

        assertTrue(exception.getMessage().contains("Cannot repeat same figure in consecutive positions."));
    }

    @Test
    void ensureDifferentFiguresCanBeAddedConsecutively() {
        // Arrange
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, new DSLVersion("1.1.1"));

        // Criação correta das Figures
        Figure figure1 = new Figure(
                new CatalogCode("FG-00000001"),
                new Version("1.0"),
                FigureType.PUBLIC,
                new Description("Basic circle formation"),
                new Duration(10),
                new DSLCode("code"),
                new DSLVersion("1.0"),
                Collections.emptyList()
        );
        Figure figure2 = new Figure(
                new CatalogCode("FG-00000002"),
                new Version("1.0"),
                FigureType.PUBLIC,
                new Description("Basic square formation"),
                new Duration(10),
                new DSLCode("code"),
                new DSLVersion("1.0"),
                Collections.emptyList()
        );

        // Create DroneTypeModel lists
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
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, new DSLVersion("1.1.1"));

        // Criação correta das Figures
        Figure figure1 = new Figure(
                new CatalogCode("FG-00000001"),
                new Version("1.0"),
                FigureType.PUBLIC,
                new Description("Basic circle formation"),
                new Duration(10),
                new DSLCode("code"),
                new DSLVersion("1.0"),
                Collections.emptyList()
        );
        Figure figure2 = new Figure(
                new CatalogCode("FG-00000002"),
                new Version("1.0"),
                FigureType.PUBLIC,
                new Description("Basic square formation"),
                new Duration(10),
                new DSLCode("code"),
                new DSLVersion("1.0"),
                Collections.emptyList()
        );

        // Create DroneTypeModel lists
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
    void ensureStatusCanBeChangedSuccessfully() {
        // Arrange
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, new DSLVersion("1.1.1"));
        assertEquals(ProposalStatus.NOT_SIMULATED, proposal.getProposalStatus());

        // Act
        proposal.simulateProposalApproved();

        // Assert
        assertEquals(ProposalStatus.SIMULATION_APPROVED, proposal.getProposalStatus());
    }

    @Test
    void ensureChangingToNotSimulatedClearsSimulationReport() {
        // Arrange
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, new DSLVersion("1.1.1"));
        SimulationReport report = new SimulationReport("Simulation successful");
        proposal.assignSimulationReport(report);
        assertNotNull(proposal.getSimulationReport());

        // Act
        proposal.markAsNotSimulated();

        // Assert
        assertNull(proposal.getSimulationReport());
    }

    @Test
    void ensureVideoUrlCanBeUpdated() {
        // Arrange
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, new DSLVersion("1.1.1"));
        String videoUrl = "https://www.example.com/video.mp4";

        // Act
        proposal.updateVideoUrl(videoUrl);

        // Assert
        assertNotNull(proposal.getVideo());
        assertEquals(videoUrl, proposal.getVideo().getVideoPath());
    }

    @Test
    void ensureVideoCanBeAssigned() {
        // Arrange
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, new DSLVersion("1.1.1"));
        Video newVideo = new Video("example.com/new-video");

        // Act
        proposal.assignVideo(newVideo);

        // Assert
        assertEquals(newVideo, proposal.getVideo());
    }

    @Test
    void ensureSimulationReportCanBeAssigned() {
        // Arrange
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, new DSLVersion("1.1.1"));
        SimulationReport report = new SimulationReport("Simulation completed successfully");

        // Act
        proposal.assignSimulationReport(report);

        // Assert
        assertEquals(report, proposal.getSimulationReport());
    }

    @Test
    void ensureProposalCanBeApproved() {
        // Arrange
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, new DSLVersion("1.1.1"));

        // Act
        proposal.approveProposal();

        // Assert
        assertEquals(ProposalStatus.APPROVED, proposal.getProposalStatus());
    }

    @Test
    void ensureProposalCanBeRejected() {
        // Arrange
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, new DSLVersion("1.1.1"));

        // Act
        proposal.rejectProposal("not waNTED");

        // Assert
        assertEquals(ProposalStatus.NOT_APPROVED, proposal.getProposalStatus());
    }

    @Test
    void ensureSimulationCanBeApproved() {
        // Arrange
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, new DSLVersion("1.1.1"));

        // Act
        proposal.simulateProposalApproved();

        // Assert
        assertEquals(ProposalStatus.SIMULATION_APPROVED, proposal.getProposalStatus());
    }

    @Test
    void ensureSimulationCanBeRejected() {
        // Arrange
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, new DSLVersion("1.1.1"));

        // Act
        proposal.simulateProposalRejected();

        // Assert
        assertEquals(ProposalStatus.SIMULATION_FAILED, proposal.getProposalStatus());
    }

    @Test
    void ensureFiguresListIsUnmodifiable() {
        // Arrange
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, new DSLVersion("1.1.1"));

        Figure figure = new Figure(
                new CatalogCode("FG-00000001"),
                new Version("1.0"),
                FigureType.PUBLIC,
                new Description("Basic circle formation"),
                new Duration(10),
                new DSLCode("code"),
                new DSLVersion("1.0"),
                Collections.emptyList()
        );

        List<AssociatedFigure> associatedFigures = new ArrayList<>();
        associatedFigures.add(new AssociatedFigure(droneModel, "LED", figure, 0));

        proposal.addFigure(associatedFigures);

        // Act
        List<Figure> figures = proposal.getFigures();

        // Assert
        assertThrows(UnsupportedOperationException.class, () -> figures.add(
                new Figure(
                        new CatalogCode("FG-00000002"),
                        new Version("1.0"),
                        FigureType.PUBLIC,
                        new Description("Basic square formation"),
                        new Duration(10),
                        new DSLCode("code"),
                        new DSLVersion("1.0"),
                        Collections.emptyList()
                )
        ));
        assertThrows(UnsupportedOperationException.class, () -> figures.remove(0));
    }

    @Test
    void ensureTwoProposalsWithSameIdAreEqual() {
        // Arrange
        ShowProposal proposal1 = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, new DSLVersion("1.1.1"));
        ShowProposal proposal2 = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, new DSLVersion("1.1.1"));

        // Act & Assert
        assertEquals(proposal1, proposal2);
        assertEquals(proposal1.hashCode(), proposal2.hashCode());
    }

    @Test
    void ensureTwoProposalsWithSameShowRequestAreEqual() {
        // Arrange
        ShowProposal proposal1 = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, new DSLVersion("1.1.1"));
        ShowProposal proposal2 = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, new DSLVersion("1.1.1"));

        // Act & Assert
        assertEquals(proposal1, proposal2);
        assertEquals(proposal1.hashCode(), proposal2.hashCode());
    }

    @Test
    void ensureProposalIsEqualToItself() {
        // Arrange
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, new DSLVersion("1.1.1"));

        // Act & Assert
        assertEquals(proposal, proposal);
    }

    @Test
    void ensureProposalIsNotEqualToNull() {
        // Arrange
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, new DSLVersion("1.1.1"));

        // Act & Assert
        assertNotEquals(proposal, null);
    }

    @Test
    void ensureProposalIsNotEqualToDifferentClass() {
        // Arrange
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, new DSLVersion("1.1.1"));
        String otherObject = "Not a ShowProposal";

        // Act & Assert
        assertNotEquals(proposal, otherObject);
    }

    @Test
    void ensureAddingNullAssociationThrowsException() {
        // Arrange
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, new DSLVersion("1.1.1"));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> proposal.addFigure(null)
        );
        assertEquals("Association cannot be null.", exception.getMessage());
    }

    @Test
    void ensureAddingEmptyAssociationThrowsException() {
        // Arrange
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, new DSLVersion("1.1.1"));
        List<AssociatedFigure> emptyList = new ArrayList<>();

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> proposal.addFigure(emptyList)
        );
        assertEquals("Association cannot be null.", exception.getMessage());
    }

    @Test
    void ensureAddingConsecutiveIdenticalFigureThrowsException() {
        // Arrange
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, new DSLVersion("1.1.1"));

        CatalogCode code = new CatalogCode("FG-34598762");
        Figure figure = new Figure(code, new Version("1.0"), FigureType.PUBLIC, new Description("Duplicate"), new Duration(10), new DSLCode("code"), new DSLVersion("1.0"), List.of());

        // Add first figure at position 0
        List<AssociatedFigure> first = List.of(new AssociatedFigure(droneModel, "LED", figure, 0));
        proposal.addFigure(first);

        // Try to add the same figure at position 1 (consecutive)
        List<AssociatedFigure> second = List.of(new AssociatedFigure(droneModel, "LED", figure, 1));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> proposal.addFigure(second)
        );
        assertEquals("Cannot repeat same figure in consecutive positions.", exception.getMessage());
    }

    @Test
    void ensureAddingSameFigureWithGapIsAccepted() {
        // Arrange
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, new DSLVersion("1.1.1"));

        CatalogCode code = new CatalogCode("FG-11111111");
        Figure figure = new Figure(code, new Version("1.0"), FigureType.PUBLIC, new Description("Reused later"), new Duration(10), new DSLCode("code"), new DSLVersion("1.0"), List.of());

        Figure otherFigure = new Figure(new CatalogCode("FG-78098847"), new Version("1.0"), FigureType.PUBLIC, new Description("Other"), new Duration(10), new DSLCode("code"), new DSLVersion("1.0"), List.of());

        proposal.addFigure(List.of(new AssociatedFigure(droneModel, "LED", figure, 0)));
        proposal.addFigure(List.of(new AssociatedFigure(droneModel, "LED", otherFigure, 1)));

        // Should be allowed: not consecutive with same figure
        assertDoesNotThrow(() -> proposal.addFigure(List.of(new AssociatedFigure(droneModel, "LED", figure, 2))));
    }

    @Test
    void ensureAddingDifferentFiguresConsecutivelyIsAccepted() {
        // Arrange
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, new DSLVersion("1.1.1"));

        Figure figure1 = new Figure(new CatalogCode("FG-34299992"), new Version("1.0"), FigureType.PUBLIC, new Description("Figure A"), new Duration(10), new DSLCode("code"), new DSLVersion("1.0"), List.of());
        Figure figure2 = new Figure(new CatalogCode("FG-43000032"), new Version("1.0"), FigureType.PUBLIC, new Description("Figure B"), new Duration(10), new DSLCode("code"), new DSLVersion("1.0"), List.of());

        // Add figure at position 0
        proposal.addFigure(List.of(new AssociatedFigure(droneModel, "LED", figure1, 0)));

        // Add different figure at position 1 (consecutive, but allowed)
        assertDoesNotThrow(() -> proposal.addFigure(List.of(new AssociatedFigure(droneModel, "LED", figure2, 1))));
    }

    @Test
    void ensureGetDroneModelQuantityMapReturnsUnmodifiableMap() {
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, new DSLVersion("1.1.1"));

        DroneModelQuantity d1 = new DroneModelQuantity(droneModel, 5);
        proposal.addDroneModel(List.of(d1));

        Map<DroneModel, Integer> map = proposal.getDroneModelQuantityMap();

        assertEquals(1, map.size());
        assertEquals(5, map.get(droneModel));

        // Map should be unmodifiable
        assertThrows(UnsupportedOperationException.class, () -> map.put(droneModel, 10));
    }


    @Test
    void ensureAddDroneModelAddsEntries() {
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, new DSLVersion("1.1.1"));

        DroneModelQuantity d1 = new DroneModelQuantity(droneModel, 3);
        proposal.addDroneModel(List.of(d1));

        List<DroneModelQuantity> quantities = proposal.getDroneModelQuantities();
        assertEquals(1, quantities.size());
        assertEquals(d1, quantities.get(0));
    }

    @Test
    void ensureAddDroneModelNullThrowsException() {
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, new DSLVersion("1.1.1"));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> proposal.addDroneModel(null)
        );

        assertEquals("Model cannot be null and quantity must be > 0.", exception.getMessage());
    }

    @Test
    void ensureClearAllDroneModelQuantitiesEmptiesList() {
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, new DSLVersion("1.1.1"));

        DroneModelQuantity d1 = new DroneModelQuantity(droneModel, 3);
        proposal.addDroneModel(List.of(d1));

        proposal.clearAllDroneModelQuantities();

        assertTrue(proposal.getDroneModelQuantities().isEmpty());
    }

    @Test
    void ensureGetDroneModelQuantitiesReturnsUnmodifiableList() {
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, new DSLVersion("1.1.1"));

        DroneModelQuantity d1 = new DroneModelQuantity(droneModel, 3);
        proposal.addDroneModel(List.of(d1));

        List<DroneModelQuantity> quantities = proposal.getDroneModelQuantities();

        assertThrows(UnsupportedOperationException.class, () -> quantities.add(d1));
    }


    @Test
    void ensureMarkAsSentSetsStatus() {
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, new DSLVersion("1.1.1"));

        proposal.markAsSent();

        assertEquals(ProposalStatus.SENT, proposal.getProposalStatus());
    }

    @Test
    void ensureCustomerApprovalSetsStatus() {
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, new DSLVersion("1.1.1"));

        proposal.customerApproval();

        assertEquals(ProposalStatus.CUSTOMER_APPROVED, proposal.getProposalStatus());
    }

    @Test
    void ensureGetRejectionReasonReturnsCorrectValue() {
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, new DSLVersion("1.1.1"));

        // Initially null
        assertNull(proposal.getRejectionReason());

        String reason = "Client rejected proposal";
        proposal.rejectProposal(reason);

        assertEquals(reason, proposal.getRejectionReason());
    }

    @Test
    void ensureGetShowProposalIdentifierReturnsCorrectIdentifier() {
        ShowProposal proposal = new ShowProposal(identifier, showRequest, numberOfDrones, schedule, duration, price, location, template, new DSLVersion("1.1.1"));

        assertEquals(identifier, proposal.getShowProposalIdentifier());
    }


}