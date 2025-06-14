package controller;

import domain.plugin.Plugin;
import domain.proposalTemplate.Document;
import domainDTO.DocumentDTO;
import domainDTO.mapper.ShowProposalTemplateMapper;
import factory.DomainFactory;
import factory.PluginFactory;
import repository.ShowProposalTemplateRepository;
import services.auditLog.ActionHistoryService;
import services.plugins.strategy.ExecutionStrategy;
import utils.FileReader;
import utils.NotificationService;

import java.util.List;

/**
 * Controller responsible for managing show proposal templates in the system.
 * This class handles:
 * - Template creation and management
 * - Template loading from files
 * - Template validation and storage
 * - Template retrieval operations
 * <p>
 * All operations are logged through the ActionHistoryService for audit purposes.
 */
public class ShowProposalTemplateController {

    private final ShowProposalTemplateRepository templateRepository;
    private final ActionHistoryService actionHistoryService;

    /**
     * Initializes a new ShowProposalTemplateController.
     * Sets up the template repository and action history service for logging.
     */
    public ShowProposalTemplateController() {
        templateRepository = new ShowProposalTemplateRepository();
        actionHistoryService = new ActionHistoryService();
    }

    /**
     * Finds a specific template by its unique identifier.
     *
     * @param id The unique identifier of the template
     * @return The Document object representing the template, or null if not found
     */
    public Document findById(Long id) {
        return templateRepository.findById(id);
    }

    /**
     * Creates a new show proposal template in the system.
     *
     * @param name           The name of the new template
     * @param description    A description of the template's purpose
     * @param language       The programming language used in the template
     * @param contentPath    The path to the file containing the template content
     * @param pluginCodePath The path to the plugin grammar file for validation
     */
    public void createNewTemplate(String name, String description, String language, String contentPath, String pluginCodePath) {
        try {
            String pluginCode = FileReader.readCompleteFile(pluginCodePath);
            String grammarName = FileReader.readGrammarName(pluginCodePath);

            String content = FileReader.readCompleteFile(contentPath);

            if (templateRepository.findAll().stream().anyMatch(t -> t.getContent().equals(content))) {
                NotificationService.error("Template with the same content already exists.");
                return;
            }

            Document template = DomainFactory.createTemplate(
                    name,
                    content,
                    description,
                    language,
                    pluginCode,
                    grammarName
            );

            if (validateTemplate(template.getContent(), template.getPluginCode())) {
                templateRepository.save(template);
                actionHistoryService.logAction("CREATE", "SHOW PROPOSAL TEMPLATE", "Proposal template " + name + " saved.");
                NotificationService.success("Template created successfully.");
            } else {
                NotificationService.error("Template validation failed.");
            }


        } catch (Exception e) {
            NotificationService.error("Error creating new template: " + e.getMessage());
        }
    }

    /**
     * Retrieves all templates as DTOs for safe data transfer.
     *
     * @return A list of DocumentDTO objects representing all templates
     */
    public List<DocumentDTO> getAllTemplateDTOs() {
        List<Document> templates = templateRepository.findAll();
        return ShowProposalTemplateMapper.toDTOList(templates);
    }

    /**
     * Validates the provided template content using the strategy associated with the given plugin.
     * <p>
     * The method uses a {@link PluginFactory} to retrieve the appropriate {@link ExecutionStrategy}
     * for the specified plugin. The strategy then performs the actual validation.
     * </p>
     *
     * @param templateContent the raw content of the proposal template to be validated.
     * @param pluginCode      the {@link Plugin} indicating which validation strategy should be used.
     * @return {@code true} if the template content is valid according to the selected strategy; {@code false} otherwise.
     */
    public boolean validateTemplate(String templateContent, Plugin pluginCode) {
        PluginFactory pluginFactory = new PluginFactory();
        ExecutionStrategy executionStrategy = pluginFactory.getStrategy(pluginCode);
        return executionStrategy.validate(pluginCode, templateContent);
    }
}
