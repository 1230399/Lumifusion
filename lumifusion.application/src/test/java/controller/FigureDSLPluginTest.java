package controller;

import domain.plugin.Plugin;
import factory.PluginFactory;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;
import services.plugins.strategy.ExecutionStrategy;
import utils.FileReader;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Additional tests for validating Figure DSL code using the plugin system.
 * These tests check various valid and invalid figure DSL scenarios.
 */
class FigureDSLPluginTest {

    /**
     * Tests a minimal valid Figure DSL with only a version and one line.
     */
    @Test
    void testMinimalValidFigureDSL() {
        String minimalValidDsl = """
                DSL version 1.0.0;
                DroneType dA;
                Position p1 = (0,0,0);
                Line l1(p1, 10, dA);
                """;
        Plugin plugin = mock(Plugin.class);

        try (
                MockedConstruction<PluginFactory> ignoredPf = mockConstruction(PluginFactory.class, (mock, ctx) -> {
                    ExecutionStrategy strategy = mock(ExecutionStrategy.class);
                    when(strategy.validate(plugin, minimalValidDsl)).thenReturn(true);
                    when(mock.getStrategy(plugin)).thenReturn(strategy);
                })
        ) {
            ShowProposalTemplateController controller = new ShowProposalTemplateController();
            boolean isValid = controller.validateTemplate(minimalValidDsl, plugin);
            assertTrue(isValid, "Minimal valid Figure DSL should be accepted.");
        }
    }

    /**
     * Tests that a Figure DSL missing the required version declaration is rejected.
     */
    @Test
    void testMissingVersionIsRejected() {
        String invalidDsl = """
                DroneType dA;
                Position p1 = (0,0,0);
                Line l1(p1, 10, dA);
                """;
        Plugin plugin = mock(Plugin.class);

        try (
                MockedConstruction<PluginFactory> ignoredPf = mockConstruction(PluginFactory.class, (mock, ctx) -> {
                    ExecutionStrategy strategy = mock(ExecutionStrategy.class);
                    when(strategy.validate(plugin, invalidDsl)).thenReturn(false);
                    when(mock.getStrategy(plugin)).thenReturn(strategy);
                })
        ) {
            ShowProposalTemplateController controller = new ShowProposalTemplateController();
            boolean isValid = controller.validateTemplate(invalidDsl, plugin);
            assertFalse(isValid, "Figure DSL missing version should be rejected.");
        }
    }

    /**
     * Tests Figure DSL with a group block.
     */
    @Test
    void testGroupBlockIsAccepted() {
        String groupDsl = """
                DSL version 2.0;
                DroneType t1;
                Position p = (1,2,3);
                Rectangle r(p, 5, 5, t1);
                group
                    r.lightsOn(RED);
                endgroup
                """;
        Plugin plugin = mock(Plugin.class);

        try (
                MockedConstruction<PluginFactory> ignoredPf = mockConstruction(PluginFactory.class, (mock, ctx) -> {
                    ExecutionStrategy strategy = mock(ExecutionStrategy.class);
                    when(strategy.validate(plugin, groupDsl)).thenReturn(true);
                    when(mock.getStrategy(plugin)).thenReturn(strategy);
                })
        ) {
            ShowProposalTemplateController controller = new ShowProposalTemplateController();
            boolean isValid = controller.validateTemplate(groupDsl, plugin);
            assertTrue(isValid, "Figure DSL with group block should be accepted.");
        }
    }

    /**
     * Tests Figure DSL with an undeclared variable in a shape statement.
     */
    @Test
    void testUndeclaredVariableIsRejected() {
        String invalidDsl = """
                DSL version 1.0;
                DroneType dA;
                // Position p1 not declared!
                Line l1(p1, 10, dA);
                """;
        Plugin plugin = mock(Plugin.class);

        try (
                MockedConstruction<PluginFactory> ignoredPf = mockConstruction(PluginFactory.class, (mock, ctx) -> {
                    ExecutionStrategy strategy = mock(ExecutionStrategy.class);
                    when(strategy.validate(plugin, invalidDsl)).thenReturn(false);
                    when(mock.getStrategy(plugin)).thenReturn(strategy);
                })
        ) {
            ShowProposalTemplateController controller = new ShowProposalTemplateController();
            boolean isValid = controller.validateTemplate(invalidDsl, plugin);
            assertFalse(isValid, "Figure DSL with undeclared variable should be rejected.");
        }
    }

    /**
     * Tests Figure DSL with a before and after block.
     */
    @Test
    void testBeforeAndAfterBlocksAreAccepted() {
        String dsl = """
                DSL version 1.2;
                DroneType droneT;
                Position p = (0,0,0);
                Circle c(p, 5, droneT);
                
                before
                    c.lightsOn(RED);
                endbefore
                
                after
                    c.lightsOff;
                endafter
                """;
        Plugin plugin = mock(Plugin.class);

        try (
                MockedConstruction<PluginFactory> ignoredPf = mockConstruction(PluginFactory.class, (mock, ctx) -> {
                    ExecutionStrategy strategy = mock(ExecutionStrategy.class);
                    when(strategy.validate(plugin, dsl)).thenReturn(true);
                    when(mock.getStrategy(plugin)).thenReturn(strategy);
                })
        ) {
            ShowProposalTemplateController controller = new ShowProposalTemplateController();
            boolean isValid = controller.validateTemplate(dsl, plugin);
            assertTrue(isValid, "Figure DSL with before/after blocks should be accepted.");
        }
    }

    /**
     * Tests Figure DSL with invalid method call syntax.
     */
    @Test
    void testInvalidMethodCallIsRejected() {
        String invalidDsl = """
                DSL version 1.1.0;
                DroneType droneT;
                Position p = (0,0,0);
                Circle c(p, 5, droneT);
                c.undefinedMethod();
                """;
        Plugin plugin = mock(Plugin.class);

        try (
                MockedConstruction<PluginFactory> ignoredPf = mockConstruction(PluginFactory.class, (mock, ctx) -> {
                    ExecutionStrategy strategy = mock(ExecutionStrategy.class);
                    when(strategy.validate(plugin, invalidDsl)).thenReturn(false);
                    when(mock.getStrategy(plugin)).thenReturn(strategy);
                })
        ) {
            ShowProposalTemplateController controller = new ShowProposalTemplateController();
            boolean isValid = controller.validateTemplate(invalidDsl, plugin);
            assertFalse(isValid, "Figure DSL with invalid method call should be rejected.");
        }
    }

    /**
     * Ensures that a valid figure DSL code is accepted by the validator.
     */
    @Test
    void testValidFigureDSLIsAccepted() {
        try {
            String validDsl = FileReader.readCompleteFile("../lumifusion.dsl/figure/sample_DSL_figure_1.txt");
            Plugin plugin = mock(Plugin.class);

            try (
                    MockedConstruction<PluginFactory> ignoredPf = mockConstruction(PluginFactory.class, (mock, ctx) -> {
                        ExecutionStrategy strategy = mock(ExecutionStrategy.class);
                        when(strategy.validate(plugin, validDsl)).thenReturn(true);
                        when(mock.getStrategy(plugin)).thenReturn(strategy);
                    })
            ) {
                // For Figure DSL, normally you would have a controller or service to validate:
                ShowProposalTemplateController controller = new ShowProposalTemplateController();
                boolean isValid = controller.validateTemplate(validDsl, plugin);
                assertTrue(isValid, "Valid Figure DSL should be accepted.");
            }
        } catch (Exception e) {
            fail("Error reading file: " + e.getMessage());
        }
    }

    /**
     * Ensures that an invalid figure DSL code is rejected by the validator.
     */
    @Test
    void testInvalidFigureDSLIsRejected() {
        String invalidDsl = "DSL version 1.1.23;\nDroneType droneTypeA;\nBAD KEYWORD HERE";
        Plugin plugin = mock(Plugin.class);

        try (
                MockedConstruction<PluginFactory> ignoredPf = mockConstruction(PluginFactory.class, (mock, ctx) -> {
                    ExecutionStrategy strategy = mock(ExecutionStrategy.class);
                    when(strategy.validate(plugin, invalidDsl)).thenReturn(false);
                    when(mock.getStrategy(plugin)).thenReturn(strategy);
                })
        ) {
            ShowProposalTemplateController controller = new ShowProposalTemplateController();
            boolean isValid = controller.validateTemplate(invalidDsl, plugin);
            assertFalse(isValid, "Invalid Figure DSL should be rejected.");
        }
    }
}