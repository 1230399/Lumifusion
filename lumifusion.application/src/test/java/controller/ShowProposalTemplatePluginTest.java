package controller;

import domain.plugin.Plugin;
import domain.proposalTemplate.Document;
import factory.DomainFactory;
import factory.PluginFactory;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;
import repository.ShowProposalTemplateRepository;
import services.plugins.strategy.ExecutionStrategy;
import utils.FileReader;
import utils.NotificationService;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for validating Proposal Templates using ShowProposalTemplateController.
 * These tests only verify a validation outcome (true/false) and do not check repository operations or notifications.
 */
class ShowProposalTemplatePluginTest {

    /**
     * Ensures that a valid proposal template is accepted by the validator.
     */
    @Test
    void testValidProposalTemplateIsAccepted() {
        String validContent = "VALID PROPOSAL CONTENT";
        Plugin plugin = mock(Plugin.class);

        try (
                MockedConstruction<PluginFactory> ignoredPf = mockConstruction(PluginFactory.class, (mock, ctx) -> {
                    ExecutionStrategy strategy = mock(ExecutionStrategy.class);
                    when(strategy.validate(plugin, validContent)).thenReturn(true);
                    when(mock.getStrategy(plugin)).thenReturn(strategy);
                })
        ) {
            ShowProposalTemplateController controller = new ShowProposalTemplateController();
            boolean result = controller.validateTemplate(validContent, plugin);
            assertTrue(result, "Valid proposal template should be accepted.");
        }
    }

    /**
     * Ensures that an invalid proposal template is rejected by the validator.
     */
    @Test
    void testInvalidProposalTemplateIsRejected() {
        String invalidContent = "INVALID PROPOSAL CONTENT";
        Plugin plugin = mock(Plugin.class);

        try (
                MockedConstruction<PluginFactory> ignoredPf = mockConstruction(PluginFactory.class, (mock, ctx) -> {
                    ExecutionStrategy strategy = mock(ExecutionStrategy.class);
                    when(strategy.validate(plugin, invalidContent)).thenReturn(false);
                    when(mock.getStrategy(plugin)).thenReturn(strategy);
                })
        ) {
            ShowProposalTemplateController controller = new ShowProposalTemplateController();
            boolean result = controller.validateTemplate(invalidContent, plugin);
            assertFalse(result, "Invalid proposal template should be rejected.");
        }
    }


    /**
     * Tests that a valid template is saved and a success notification is sent.
     */
    @Test
    void testValidTemplateIsSaved() {
        String templateContent = "VALID PROPOSAL CONTENT";
        String grammarContent = "grammar content";
        String grammarName = "ProposalLanguageS2";
        Plugin plugin = mock(Plugin.class);
        Document doc = mock(Document.class);

        try (
                MockedStatic<FileReader> fr = mockStatic(FileReader.class);
                MockedStatic<DomainFactory> df = mockStatic(DomainFactory.class);
                MockedConstruction<ShowProposalTemplateRepository> ignoredRepo = mockConstruction(ShowProposalTemplateRepository.class, (mock, ctx) -> when(mock.findAll()).thenReturn(java.util.List.of()));
                MockedConstruction<PluginFactory> ignoredPf = mockConstruction(PluginFactory.class, (mock, ctx) -> {
                    ExecutionStrategy strategy = mock(ExecutionStrategy.class);
                    when(strategy.validate(any(), any())).thenReturn(true);
                    when(mock.getStrategy(any())).thenReturn(strategy);
                });
                MockedStatic<NotificationService> ns = mockStatic(NotificationService.class)
        ) {
            fr.when(() -> FileReader.readCompleteFile("grammar.g4")).thenReturn(grammarContent);
            fr.when(() -> FileReader.readGrammarName("grammar.g4")).thenReturn(grammarName);
            fr.when(() -> FileReader.readCompleteFile("template.txt")).thenReturn(templateContent);

            df.when(() -> DomainFactory.createTemplate(any(), any(), any(), any(), any(), any())).thenReturn(doc);
            when(doc.getContent()).thenReturn(templateContent);
            when(doc.getPluginCode()).thenReturn(plugin);

            ShowProposalTemplateController controller = new ShowProposalTemplateController();
            controller.createNewTemplate("name", "desc", "PT", "template.txt", "grammar.g4");

            ns.verify(() -> NotificationService.success("Template created successfully."));
        }
    }

    /**
     * Tests that a duplicate template is not saved and an error notification is sent.
     */
    @Test
    void testDuplicateTemplateIsNotSaved() {
        // Arrange
        String templateContent = "DUPLICATE CONTENT";
        String grammarContent = "grammar content";
        String grammarName = "ProposalLanguageS2";
        Document doc = mock(Document.class);

        try (
                MockedStatic<FileReader> fr = mockStatic(FileReader.class);
                MockedStatic<DomainFactory> ignoredDf = mockStatic(DomainFactory.class);
                MockedConstruction<ShowProposalTemplateRepository> ignoredRepo = mockConstruction(ShowProposalTemplateRepository.class, (mock, ctx) -> when(mock.findAll()).thenReturn(java.util.List.of(doc)));
                MockedStatic<NotificationService> ns = mockStatic(NotificationService.class)
        ) {
            fr.when(() -> FileReader.readCompleteFile("grammar.g4")).thenReturn(grammarContent);
            fr.when(() -> FileReader.readGrammarName("grammar.g4")).thenReturn(grammarName);
            fr.when(() -> FileReader.readCompleteFile("template.txt")).thenReturn(templateContent);
            when(doc.getContent()).thenReturn(templateContent);

            ShowProposalTemplateController controller = new ShowProposalTemplateController();

            // Act
            controller.createNewTemplate("name", "desc", "PT", "template.txt", "grammar.g4");

            // Assert
            ns.verify(() -> NotificationService.error("Template with the same content already exists."));
        }
    }


    /**
     * Tests that an invalid template is not saved and an error notification is sent.
     */
    @Test
    void testInvalidTemplateIsNotSaved() {
        // Arrange
        String templateContent = "INVALID CONTENT";
        String grammarContent = "grammar content";
        String grammarName = "ProposalLanguageS2";
        Plugin plugin = mock(Plugin.class);
        Document doc = mock(Document.class);

        try (
                MockedStatic<FileReader> fr = mockStatic(FileReader.class);
                MockedStatic<DomainFactory> df = mockStatic(DomainFactory.class);
                MockedConstruction<ShowProposalTemplateRepository> ignoredRepo = mockConstruction(ShowProposalTemplateRepository.class, (mock, ctx) -> when(mock.findAll()).thenReturn(java.util.List.of()));
                MockedConstruction<PluginFactory> ignoredPf = mockConstruction(PluginFactory.class, (mock, ctx) -> {
                    ExecutionStrategy strategy = mock(ExecutionStrategy.class);
                    when(strategy.validate(any(), any())).thenReturn(false);
                    when(mock.getStrategy(any())).thenReturn(strategy);
                });
                MockedStatic<NotificationService> ns = mockStatic(NotificationService.class)
        ) {
            fr.when(() -> FileReader.readCompleteFile("grammar.g4")).thenReturn(grammarContent);
            fr.when(() -> FileReader.readGrammarName("grammar.g4")).thenReturn(grammarName);
            fr.when(() -> FileReader.readCompleteFile("template.txt")).thenReturn(templateContent);

            df.when(() -> DomainFactory.createTemplate(any(), any(), any(), any(), any(), any())).thenReturn(doc);
            when(doc.getContent()).thenReturn(templateContent);
            when(doc.getPluginCode()).thenReturn(plugin);

            ShowProposalTemplateController controller = new ShowProposalTemplateController();

            // Act
            controller.createNewTemplate("name", "desc", "PT", "template.txt", "grammar.g4");

            // Assert
            ns.verify(() -> NotificationService.error("Template validation failed."));
        }
    }
}