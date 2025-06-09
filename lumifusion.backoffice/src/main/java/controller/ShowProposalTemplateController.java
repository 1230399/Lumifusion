package controller;

import domain.proposalTemplate.Document;
import domainDTO.DocumentDTO;
import domainDTO.mapper.ShowProposalTemplateMapper;
import factory.DomainFactory;
import factory.PluginFactory;
import repository.ShowProposalTemplateRepository;
import services.auditLog.ActionHistoryService;
import services.plugins.model.Plugin;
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
     * Retrieves all available show proposal templates.
     *
     * @return A list of Document objects representing all templates in the system
     */
    public List<Document> getAllTemplates() {
        return templateRepository.findAll();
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
     * Loads template content from files and creates new templates in the system.
     * This method processes template definitions from external files.
     *
     * @param path        The path to the template content file
     * @param name        The name to assign to the template
     * @param description A description of the template's purpose
     * @param language    The programming language used in the template
     * @param pluginFile  The path to the plugin grammar file for validation
     */
    public void loadTemplatesFromFiles(String path, String name, String description, String language, String pluginFile) {
        try {
            if (pluginFile == null) {
                throw new IllegalArgumentException("Plugin file is null.");
            }
            String pluginCode = FileReader.readCompleteFile(pluginFile);
            String grammarName = FileReader.readGrammarName(pluginFile);

            String templateContent = FileReader.readCompleteFile(path);

            Document template = DomainFactory.createTemplate(
                    name,
                    templateContent,
                    description,
                    language,
                    pluginCode,
                    grammarName
            );

            if (validateTemplate(template.getContent(), template.getPluginCode())) {
                actionHistoryService.logAction("CREATE", "SHOW PROPOSAL TEMPLATE", "Proposal template " + name + " saved.");
                templateRepository.save(template);
            }


        } catch (Exception e) {
            NotificationService.error("Error loading templates: " + e.getMessage());
        }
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
        List<Document> templates = getAllTemplates();
        return ShowProposalTemplateMapper.toDTOList(templates);
    }

    public boolean validateTemplate(String templateContent, Plugin pluginCode) {
        PluginFactory pluginFactory = new PluginFactory();
        ExecutionStrategy executionStrategy = pluginFactory.getStrategy(pluginCode);
        return executionStrategy.validate(pluginCode, templateContent);
    }
}
