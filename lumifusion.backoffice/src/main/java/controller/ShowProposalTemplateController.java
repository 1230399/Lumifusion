package controller;

import domain.proposalTemplate.Document;
import factory.DomainFactory;
import repository.ShowProposalTemplateRepository;
import services.auditLog.ActionHistoryService;
import services.plugins.showProposalValidator.ShowProposalTemplatePluginImpl;
import utils.FileReader;
import utils.NotificationService;

import java.util.List;

public class ShowProposalTemplateController {

    private final ShowProposalTemplateRepository templateRepository;
    private final ActionHistoryService actionHistoryService;


    public ShowProposalTemplateController() {
        templateRepository = new ShowProposalTemplateRepository();
        actionHistoryService = new ActionHistoryService();
    }

    public List<Document> getAllTemplates() {
        return templateRepository.findAll();
    }

    public Document findById(Long id) {
        return templateRepository.findById(id);
    }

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
            actionHistoryService.logAction("CREATE", "SHOW PROPOSAL TEMPLATE", "Proposal template " + name + " saved.");
            templateRepository.save(template);
        } catch (Exception e) {
            NotificationService.error("Error loading templates: " + e.getMessage());
        }
    }

    public void createNewTemplate(String content, String name, String description, String language, String pluginCode, String grammarName) {
        try {
            //Para já usa a gramática default
            ShowProposalTemplatePluginImpl plugin = new ShowProposalTemplatePluginImpl();

            if (plugin.validate(content)) {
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

}
