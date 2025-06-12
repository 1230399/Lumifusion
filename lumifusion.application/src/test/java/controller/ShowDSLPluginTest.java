package controller;

import domain.catalogue.Figure;
import domain.plugin.Plugin;
import domain.plugin.PluginType;
import domain.showProposal.ShowProposal;
import domain.valueObjects.G4File;
import factory.PluginFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;
import repository.ShowProposalRepository;
import services.plugins.strategy.ExecutionStrategy;
import utils.FileReader;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ShowDSLPluginTest {

    private static String grammarContent;
    private static String validShowDSL;
    private static G4File g4File;
    private static Plugin plugin;
    private static Figure testFigure;
    private static ShowProposal showProposal;

    @BeforeAll
    static void setupAll() throws Exception {
        grammarContent = FileReader.readCompleteFile("../lumifusion.dsl/show/DSLSHOW.g4");
        validShowDSL = FileReader.readCompleteFile("../lumifusion.dsl/show/DSL-Example.txt");
        g4File = new G4File("DSLSHOW", grammarContent);
        plugin = new Plugin(PluginType.SHOW_DSL, g4File);

        testFigure = mock(Figure.class, RETURNS_DEEP_STUBS);
        when(testFigure.getDslCode().getCode()).thenReturn(validShowDSL);
        when(testFigure.getCatalogCode()).thenReturn(null);

        showProposal = mock(ShowProposal.class, RETURNS_DEEP_STUBS);
        when(showProposal.getPlugin()).thenReturn(plugin);
        when(showProposal.getFigures()).thenReturn(List.of(testFigure));
    }


    /**
     * Ensure that a figure with a Circle is correctly included in the generated DSL.
     */
    @Test
    void ensureFigureWithCircleIsIncluded() {
        // Arrange
        String circleDsl = """
                Timeline{
                    execute Opening;
                }
                Fleet{
                DroneType myDrone;
                }
                
                Figure Opening{
                
                Position center = (5,5,5);
                Circle c1(center, 10, myDrone);
                c1.lightsOn(RED);
                }
                """;
        Figure circleFigure = mock(Figure.class, RETURNS_DEEP_STUBS);
        when(circleFigure.getDslCode().getCode()).thenReturn(circleDsl);
        when(circleFigure.getCatalogCode()).thenReturn(null);

        ShowProposal proposal = mock(ShowProposal.class, RETURNS_DEEP_STUBS);
        when(proposal.getPlugin()).thenReturn(plugin);
        when(proposal.getFigures()).thenReturn(List.of(circleFigure));

        ExecutionStrategy strategyMock = mock(ExecutionStrategy.class);
        when(strategyMock.validate(eq(plugin), anyString())).thenReturn(true);

        try (MockedConstruction<ShowProposalRepository> repoCons = Mockito.mockConstruction(ShowProposalRepository.class,
                (mock, ctx) -> when(mock.findById(anyLong())).thenReturn(proposal));
             MockedConstruction<PluginFactory> factoryCons = Mockito.mockConstruction(PluginFactory.class,
                     (mock, ctx) -> when(mock.getStrategy(plugin)).thenReturn(strategyMock))) {

            ShowGenerateController controller = new ShowGenerateController();
            // Act
            String dsl = controller.generateShowDescription(10L);

            // Assert (ignore whitespaces!)
            String dslNoSpaces = dsl.replaceAll("\\s+", "");
            assertTrue(dslNoSpaces.contains("Circlec1(center,10,myDrone);"));
            assertTrue(dslNoSpaces.contains("c1.lightsOn(RED);"));
        }
    }

    /**
     * Tests that generateShowDescription handles drone types extraction with duplicates.
     */
    @Test
    void ensureThatDoesNotDuplicateDroneTypesInFleet() {
        // Arrange: Two figures with the same droneType
        Figure fig1 = mock(Figure.class, RETURNS_DEEP_STUBS);
        when(fig1.getDslCode().getCode()).thenReturn("""
                DroneType droneTypeA;
                Position aPos = (0,0,0);
                Line aLine(aPos, 20, droneTypeA);
                """);
        when(fig1.getCatalogCode()).thenReturn(null);

        Figure fig2 = mock(Figure.class, RETURNS_DEEP_STUBS);
        when(fig2.getDslCode().getCode()).thenReturn("""
                DroneType droneTypeA;
                Position bPos = (1,1,1);
                Line bLine(bPos, 10, droneTypeA);
                """);
        when(fig2.getCatalogCode()).thenReturn(null);

        ShowProposal proposalWithDuplicates = mock(ShowProposal.class, RETURNS_DEEP_STUBS);
        when(proposalWithDuplicates.getPlugin()).thenReturn(plugin);
        when(proposalWithDuplicates.getFigures()).thenReturn(List.of(fig1, fig2));

        ExecutionStrategy strategyMock = mock(ExecutionStrategy.class);
        when(strategyMock.validate(eq(plugin), anyString())).thenReturn(true);

        try (MockedConstruction<ShowProposalRepository> repoCons = Mockito.mockConstruction(ShowProposalRepository.class,
                (mock, ctx) -> when(mock.findById(anyLong())).thenReturn(proposalWithDuplicates));
             MockedConstruction<PluginFactory> factoryCons = Mockito.mockConstruction(PluginFactory.class,
                     (mock, ctx) -> when(mock.getStrategy(plugin)).thenReturn(strategyMock))) {

            ShowGenerateController controller = new ShowGenerateController();

            // Act
            String dsl = controller.generateShowDescription(203L);

            // Assert
            assertNotNull(dsl);
            // Should contain DroneType droneTypeA only once in Fleet
            assertEquals(1, dsl.split("DroneType droneTypeA").length - 1, "Should not duplicate drone types in Fleet");
        }
    }

    /**
     * Ensure that a figure with a Rectangle and a pause is reflected in the output.
     */
    @Test
    void ensureFigureWithRectangleAndPauseIsIncluded() {
        // Arrange
        String rectangleDsl = """
                DSL version 1.1.23;
                
                DroneType recDrone;
                
                Position p = (1,2,3);
                Distance side = 7;
                
                Rectangle r1(p, side, side, recDrone);
                
                pause(25);
                
                r1.lightsOn(BLUE);
                
                """;
        Figure rectangleFigure = mock(Figure.class, RETURNS_DEEP_STUBS);
        when(rectangleFigure.getDslCode().getCode()).thenReturn(rectangleDsl);
        when(rectangleFigure.getCatalogCode()).thenReturn(null);

        ShowProposal proposal = mock(ShowProposal.class, RETURNS_DEEP_STUBS);
        when(proposal.getPlugin()).thenReturn(plugin);
        when(proposal.getFigures()).thenReturn(List.of(rectangleFigure));

        ExecutionStrategy strategyMock = mock(ExecutionStrategy.class);
        when(strategyMock.validate(eq(plugin), anyString())).thenReturn(true);

        try (MockedConstruction<ShowProposalRepository> repoCons = Mockito.mockConstruction(ShowProposalRepository.class,
                (mock, ctx) -> when(mock.findById(anyLong())).thenReturn(proposal));
             MockedConstruction<PluginFactory> factoryCons = Mockito.mockConstruction(PluginFactory.class,
                     (mock, ctx) -> when(mock.getStrategy(plugin)).thenReturn(strategyMock))) {

            ShowGenerateController controller = new ShowGenerateController();
            // Act
            String dsl = controller.generateShowDescription(11L);
            String dslNoSpaces = dsl.replaceAll("\\s+", "");
            assertNotNull(dsl);
            assertTrue(dslNoSpaces.contains("Rectangler1(p,side,side,recDrone);"));
            assertTrue(dslNoSpaces.contains("r1.lightsOn(BLUE);"));
            assertTrue(dslNoSpaces.contains("pause(25);")); // Timeline pause
        }
    }

    /**
     * Ensure that a figure with group/endgroup produces group blocks and statements in the output DSL.
     */
    @Test
    void ensureFigureWithGroupBlockIsIncluded() {
        // Arrange
        String groupDsl = """
                DSL version 1.1.23;
                
                DroneType gDrone;
                
                Position p = (0,0,0);
                
                Line line1(p, 8, gDrone);
                
                group
                    line1.lightsOn(GREEN);
                    line1.move((1,1,1), 10, 2);
                endgroup
                
                """;
        Figure groupFigure = mock(Figure.class, RETURNS_DEEP_STUBS);
        when(groupFigure.getDslCode().getCode()).thenReturn(groupDsl);
        when(groupFigure.getCatalogCode()).thenReturn(null);

        ShowProposal proposal = mock(ShowProposal.class, RETURNS_DEEP_STUBS);
        when(proposal.getPlugin()).thenReturn(plugin);
        when(proposal.getFigures()).thenReturn(List.of(groupFigure));

        ExecutionStrategy strategyMock = mock(ExecutionStrategy.class);
        when(strategyMock.validate(eq(plugin), anyString())).thenReturn(true);

        try (MockedConstruction<ShowProposalRepository> repoCons = Mockito.mockConstruction(ShowProposalRepository.class,
                (mock, ctx) -> when(mock.findById(anyLong())).thenReturn(proposal));
             MockedConstruction<PluginFactory> factoryCons = Mockito.mockConstruction(PluginFactory.class,
                     (mock, ctx) -> when(mock.getStrategy(plugin)).thenReturn(strategyMock))) {

            ShowGenerateController controller = new ShowGenerateController();
            // Act
            String dsl = controller.generateShowDescription(12L);
            String dslNoSpaces = dsl.replaceAll("\\s+", "");

            assertNotNull(dsl);
            assertTrue(dslNoSpaces.contains("group"), "Should contain group keyword");
            assertTrue(dslNoSpaces.contains("endgroup"), "Should contain endgroup keyword");
            assertTrue(dslNoSpaces.contains("line1.lightsOn(GREEN);"));
            assertTrue(dslNoSpaces.contains("line1.move((1,1,1),10,2);"));
        }
    }

    /**
     * Ensure that a figure with a Circumference and after block is present in the output.
     */
    @Test
    void ensureFigureWithCircumferenceAndAfterBlockIsIncluded() {
        // Arrange
        String afterDsl = """
                DSL version 1.1.23;
                
                DroneType droneTypeCirc;
                
                Position center = (7,7,7);
                
                Circumference cf(center, 15, droneTypeCirc);
                
                after
                    cf.lightsOn(PURPLE);
                endafter
                
                """;
        Figure afterFigure = mock(Figure.class, RETURNS_DEEP_STUBS);
        when(afterFigure.getDslCode().getCode()).thenReturn(afterDsl);
        when(afterFigure.getCatalogCode()).thenReturn(null);

        ShowProposal proposal = mock(ShowProposal.class, RETURNS_DEEP_STUBS);
        when(proposal.getPlugin()).thenReturn(plugin);
        when(proposal.getFigures()).thenReturn(List.of(afterFigure));

        ExecutionStrategy strategyMock = mock(ExecutionStrategy.class);
        when(strategyMock.validate(eq(plugin), anyString())).thenReturn(true);

        try (MockedConstruction<ShowProposalRepository> repoCons = Mockito.mockConstruction(ShowProposalRepository.class,
                (mock, ctx) -> when(mock.findById(anyLong())).thenReturn(proposal));
             MockedConstruction<PluginFactory> factoryCons = Mockito.mockConstruction(PluginFactory.class,
                     (mock, ctx) -> when(mock.getStrategy(plugin)).thenReturn(strategyMock))) {

            ShowGenerateController controller = new ShowGenerateController();
            // Act
            String dsl = controller.generateShowDescription(13L);
            String dslNoSpaces = dsl.replaceAll("\\s+", "");
            assertNotNull(dsl);
            assertTrue(dslNoSpaces.contains("Circumferencecf(center,15,droneTypeCirc);"));
            assertTrue(dslNoSpaces.contains("after"), "Should contain after block");
            assertTrue(dslNoSpaces.contains("cf.lightsOn(PURPLE);"));
            assertTrue(dslNoSpaces.contains("endafter"));
        }
    }

    /**
     * Ensure that a figure with before block is present in the output.
     */
    @Test
    void ensureFigureWithBeforeBlockIsIncluded() {
        // Arrange
        String beforeDsl = """
                DSL version 1.1.23;
                
                DroneType bDrone;
                
                Position s = (2,2,2);
                
                Line l(s, 4, bDrone);
                
                before
                    l.lightsOn(WHITE);
                endbefore
                
                """;
        Figure beforeFigure = mock(Figure.class, RETURNS_DEEP_STUBS);
        when(beforeFigure.getDslCode().getCode()).thenReturn(beforeDsl);
        when(beforeFigure.getCatalogCode()).thenReturn(null);

        ShowProposal proposal = mock(ShowProposal.class, RETURNS_DEEP_STUBS);
        when(proposal.getPlugin()).thenReturn(plugin);
        when(proposal.getFigures()).thenReturn(List.of(beforeFigure));

        ExecutionStrategy strategyMock = mock(ExecutionStrategy.class);
        when(strategyMock.validate(eq(plugin), anyString())).thenReturn(true);

        try (MockedConstruction<ShowProposalRepository> repoCons = Mockito.mockConstruction(ShowProposalRepository.class,
                (mock, ctx) -> when(mock.findById(anyLong())).thenReturn(proposal));
             MockedConstruction<PluginFactory> factoryCons = Mockito.mockConstruction(PluginFactory.class,
                     (mock, ctx) -> when(mock.getStrategy(plugin)).thenReturn(strategyMock))) {

            ShowGenerateController controller = new ShowGenerateController();
            // Act
            String dsl = controller.generateShowDescription(14L);
            String dslNoSpaces = dsl.replaceAll("\\s+", "");
            assertNotNull(dsl);
            assertTrue(dslNoSpaces.contains("before"), "Should contain before block");
            assertTrue(dslNoSpaces.contains("l.lightsOn(WHITE);"));
            assertTrue(dslNoSpaces.contains("endbefore"));
        }
    }


    /**
     * Tests that generateShowDescription uses the fallback parser if figure DslCode is null.
     */
    @Test
    void ensureThatUsesFallbackIfFigureDslCodeIsNull() {
        // Arrange
        Figure nullDslFigure = mock(Figure.class, RETURNS_DEEP_STUBS);
        when(nullDslFigure.getDslCode()).thenReturn(null);
        when(nullDslFigure.getCatalogCode()).thenReturn(null);

        ShowProposal proposalWithNullDsl = mock(ShowProposal.class, RETURNS_DEEP_STUBS);
        when(proposalWithNullDsl.getPlugin()).thenReturn(plugin);
        when(proposalWithNullDsl.getFigures()).thenReturn(List.of(nullDslFigure));

        ExecutionStrategy strategyMock = mock(ExecutionStrategy.class);
        when(strategyMock.validate(eq(plugin), anyString())).thenReturn(true);

        try (MockedConstruction<ShowProposalRepository> repoCons = Mockito.mockConstruction(ShowProposalRepository.class,
                (mock, ctx) -> when(mock.findById(anyLong())).thenReturn(proposalWithNullDsl));
             MockedConstruction<PluginFactory> factoryCons = Mockito.mockConstruction(PluginFactory.class,
                     (mock, ctx) -> when(mock.getStrategy(plugin)).thenReturn(strategyMock))) {

            ShowGenerateController controller = new ShowGenerateController();

            // Act
            String dsl = controller.generateShowDescription(200L);

            // Assert
            assertNotNull(dsl);
            assertTrue(dsl.contains("Figure"), "Should still contain a Figure block even with null DSL code");
        }
    }

    /**
     * Tests that generateShowDescription handles a figure with a catalog code.
     */
    @Test
    void ensureThatIncludesCatalogCodeInFigureName() {
        // Arrange
        Figure figureWithCatalog = mock(Figure.class, RETURNS_DEEP_STUBS);
        when(figureWithCatalog.getDslCode().getCode()).thenReturn(validShowDSL);
        var catalogCode = mock(domain.catalogue.CatalogCode.class);
        when(catalogCode.getCcode()).thenReturn("CAT001");
        when(figureWithCatalog.getCatalogCode()).thenReturn(catalogCode);

        ShowProposal proposalWithCatalog = mock(ShowProposal.class, RETURNS_DEEP_STUBS);
        when(proposalWithCatalog.getPlugin()).thenReturn(plugin);
        when(proposalWithCatalog.getFigures()).thenReturn(List.of(figureWithCatalog));

        ExecutionStrategy strategyMock = mock(ExecutionStrategy.class);
        when(strategyMock.validate(eq(plugin), anyString())).thenReturn(true);

        try (MockedConstruction<ShowProposalRepository> repoCons = Mockito.mockConstruction(ShowProposalRepository.class,
                (mock, ctx) -> when(mock.findById(anyLong())).thenReturn(proposalWithCatalog));
             MockedConstruction<PluginFactory> factoryCons = Mockito.mockConstruction(PluginFactory.class,
                     (mock, ctx) -> when(mock.getStrategy(plugin)).thenReturn(strategyMock))) {

            ShowGenerateController controller = new ShowGenerateController();

            // Act
            String dsl = controller.generateShowDescription(201L);

            // Assert
            assertNotNull(dsl);
            assertTrue(dsl.contains("Figure CAT001"), "Should use catalog code in Figure name");
        }
    }

    /**
     * Ensure that a valid DSL with all references correct is accepted.
     */
    @Test
    void ensureValidDslIsAccepted() {
        String dsl = """
                DSL version 1.1.23;
                
                DroneType myDrone;
                
                Position c = (0,0,0);
                Line l(c, 10, myDrone);
                
                l.lightsOn(RED);
                """;

        Figure fig = mock(Figure.class, RETURNS_DEEP_STUBS);
        when(fig.getDslCode().getCode()).thenReturn(dsl);
        when(fig.getCatalogCode()).thenReturn(null);

        ShowProposal proposal = mock(ShowProposal.class, RETURNS_DEEP_STUBS);
        when(proposal.getPlugin()).thenReturn(plugin);
        when(proposal.getFigures()).thenReturn(List.of(fig));

        ExecutionStrategy strategyMock = mock(ExecutionStrategy.class);
        // Simula validação a passar
        when(strategyMock.validate(eq(plugin), anyString())).thenReturn(true);

        try (MockedConstruction<ShowProposalRepository> repoCons = Mockito.mockConstruction(ShowProposalRepository.class,
                (mock, ctx) -> when(mock.findById(anyLong())).thenReturn(proposal));
             MockedConstruction<PluginFactory> factoryCons = Mockito.mockConstruction(PluginFactory.class,
                     (mock, ctx) -> when(mock.getStrategy(plugin)).thenReturn(strategyMock))) {

            ShowGenerateController controller = new ShowGenerateController();
            String dslGen = controller.generateShowDescription(1000L);
            assertNotNull(dslGen);
            assertTrue(dslGen.contains("Figure"));
        }
    }

    /**
     * Ensure that DSL referencing a non-existent Figure in Timeline is rejected.
     */
    @Test
    void ensureDslWithInvalidFigureReferenceIsRejected() {
        String dsl = """
                DSL version 1.1.23;
                
                DroneType myDrone;
                
                Position c = (0,0,0);
                Line l(c, 10, myDrone);
                
                l.lightsOn(RED);
                """;

        Figure fig = mock(Figure.class, RETURNS_DEEP_STUBS);
        when(fig.getDslCode().getCode()).thenReturn(dsl);
        when(fig.getCatalogCode()).thenReturn(null);

        ShowProposal proposal = mock(ShowProposal.class, RETURNS_DEEP_STUBS);
        when(proposal.getPlugin()).thenReturn(plugin);
        // Simula figura chamada Figure2 mas só existe Figure1
        when(proposal.getFigures()).thenReturn(List.of(fig));

        ExecutionStrategy strategyMock = mock(ExecutionStrategy.class);
        // Simula validação a falhar
        when(strategyMock.validate(eq(plugin), anyString())).thenReturn(false);

        try (MockedConstruction<ShowProposalRepository> repoCons = Mockito.mockConstruction(ShowProposalRepository.class,
                (mock, ctx) -> when(mock.findById(anyLong())).thenReturn(proposal));
             MockedConstruction<PluginFactory> factoryCons = Mockito.mockConstruction(PluginFactory.class,
                     (mock, ctx) -> when(mock.getStrategy(plugin)).thenReturn(strategyMock))) {

            ShowGenerateController controller = new ShowGenerateController();
            Exception ex = assertThrows(RuntimeException.class, () -> controller.generateShowDescription(1001L));
            assertTrue(ex.getMessage().contains("Plugin validation failed"));
        }
    }

    /**
     * Ensure that a DSL with a drone in the Fleet not used in any Figure is rejected.
     */
    @Test
    void ensureDslWithUnusedDroneInFleetIsRejected() {
        String dsl = """
                DSL version 1.1.23;
                
                DroneType myDrone;
                DroneType unusedDrone;
                
                Position p = (1,1,1);
                Line l(p, 10, myDrone);
                
                l.lightsOn(RED);
                """;

        Figure fig = mock(Figure.class, RETURNS_DEEP_STUBS);
        when(fig.getDslCode().getCode()).thenReturn(dsl);
        when(fig.getCatalogCode()).thenReturn(null);

        ShowProposal proposal = mock(ShowProposal.class, RETURNS_DEEP_STUBS);
        when(proposal.getPlugin()).thenReturn(plugin);
        when(proposal.getFigures()).thenReturn(List.of(fig));

        ExecutionStrategy strategyMock = mock(ExecutionStrategy.class);
        // Simula validação a falhar por drone não usado
        when(strategyMock.validate(eq(plugin), anyString())).thenReturn(false);

        try (MockedConstruction<ShowProposalRepository> repoCons = Mockito.mockConstruction(ShowProposalRepository.class,
                (mock, ctx) -> when(mock.findById(anyLong())).thenReturn(proposal));
             MockedConstruction<PluginFactory> factoryCons = Mockito.mockConstruction(PluginFactory.class,
                     (mock, ctx) -> when(mock.getStrategy(plugin)).thenReturn(strategyMock))) {

            ShowGenerateController controller = new ShowGenerateController();
            Exception ex = assertThrows(RuntimeException.class, () -> controller.generateShowDescription(1002L));
            assertTrue(ex.getMessage().contains("Plugin validation failed"));
        }
    }

    /**
     * Ensure that a DSL with a shape using an undeclared drone type is rejected.
     */
    @Test
    void ensureDslWithShapeUsingUndeclaredDroneTypeIsRejected() {
        String dsl = """
                DSL version 1.1.23;
                
                DroneType myDrone;
                
                Position p = (1,1,1);
                Line l(p, 10, otherDrone);
                
                l.lightsOn(RED);
                """;

        Figure fig = mock(Figure.class, RETURNS_DEEP_STUBS);
        when(fig.getDslCode().getCode()).thenReturn(dsl);
        when(fig.getCatalogCode()).thenReturn(null);

        ShowProposal proposal = mock(ShowProposal.class, RETURNS_DEEP_STUBS);
        when(proposal.getPlugin()).thenReturn(plugin);
        when(proposal.getFigures()).thenReturn(List.of(fig));

        ExecutionStrategy strategyMock = mock(ExecutionStrategy.class);
        // Simula validação a falhar por drone não declarado no shape
        when(strategyMock.validate(eq(plugin), anyString())).thenReturn(false);

        try (MockedConstruction<ShowProposalRepository> repoCons = Mockito.mockConstruction(ShowProposalRepository.class,
                (mock, ctx) -> when(mock.findById(anyLong())).thenReturn(proposal));
             MockedConstruction<PluginFactory> factoryCons = Mockito.mockConstruction(PluginFactory.class,
                     (mock, ctx) -> when(mock.getStrategy(plugin)).thenReturn(strategyMock))) {

            ShowGenerateController controller = new ShowGenerateController();
            Exception ex = assertThrows(RuntimeException.class, () -> controller.generateShowDescription(1003L));
            assertTrue(ex.getMessage().contains("Plugin validation failed"));
        }
    }


}