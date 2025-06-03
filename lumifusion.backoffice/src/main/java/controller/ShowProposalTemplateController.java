package controller;

import domain.proposalTemplate.Document;
import factory.DomainFactory;
import repository.ShowProposalTemplateRepository;
import services.auditLog.ActionHistoryService;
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

    public void loadTemplatesFromFiles(String path, String name, String description, String language) {
        try {
            String templateContent = FileReader.readCompleteFile(path);

            Document template = DomainFactory.createTemplate(
                    name,
                    templateContent,
                    description,
                    language
            );
            actionHistoryService.logAction("CREATE", "SHOW PROPOSAL TEMPLATE", "Proposal template " + name + " saved.");
            templateRepository.save(template);
        } catch (Exception e) {
            NotificationService.error("Error loading templates: " + e.getMessage());
        }
    }

}
