package controller;

import domain.proposalTemplate.Document;
import domain.valueObjects.G4File;
import domainDTO.DocumentDTO;
import domainDTO.mapper.ShowProposalTemplateMapper;
import factory.DomainFactory;
import repository.ProposalTemplateRepository;
import services.auditLog.ActionHistoryService;
import services.plugins.DSLValidatorFactory;
import services.plugins.proposalTemplate.ProposalTemplateValidator;
import utils.FileReader;
import utils.NotificationService;

import java.util.List;

public class ProposalTemplateController {

    private final ProposalTemplateRepository templateRepository;

    private final ActionHistoryService actionHistoryService;


    /**
     * Initializes a new ShowProposalTemplateController.
     * Sets up the template repository and action history service for logging.
     */
    public ProposalTemplateController() {
        templateRepository = new ProposalTemplateRepository();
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
    public void loadTemplatesFromFiles(String path, String name, String description, String language, String
            pluginFile) {
        try {
            if (pluginFile == null) {
                throw new IllegalArgumentException("Plugin file is null.");
            }
            String pluginCode = FileReader.readCompleteFile(pluginFile);
            String grammarName = FileReader.readGrammarName(pluginFile);

            G4File g4File = new G4File(grammarName, pluginCode);

            String templateContent = FileReader.readCompleteFile(path);

            if (validateTemplate(g4File, templateContent)) {

                Document template = DomainFactory.createTemplate(
                        name,
                        templateContent,
                        description,
                        language,
                        pluginCode,
                        grammarName
                );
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
    public void createNewTemplate(String name, String description, String language, String contentPath, String
            pluginCodePath) {
        try {
            String pluginCode = FileReader.readCompleteFile(pluginCodePath);
            String grammarName = FileReader.readGrammarName(pluginCodePath);

            G4File pluginFile = new G4File(grammarName, pluginCode);

            String content = FileReader.readCompleteFile(contentPath);

            if (templateRepository.findAll().stream().anyMatch(t -> t.getContent().equals(content))) {
                NotificationService.error("Template with the same content already exists.");
                return;
            }


            if (validateTemplate(pluginFile, content)) {
                Document template = DomainFactory.createTemplate(
                        name,
                        content,
                        description,
                        language,
                        pluginCode,
                        grammarName
                );
                templateRepository.save(template);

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


    public boolean validateTemplate(G4File grammarPath, String figureCode) {
        try {
            ProposalTemplateValidator validator = DSLValidatorFactory.createShowProposalValidator(grammarPath);
            return validator.validate(figureCode);

        } catch (Exception e) {
            NotificationService.error("Error validating template: " + e.getMessage());
            return false;
        }
    }


}
