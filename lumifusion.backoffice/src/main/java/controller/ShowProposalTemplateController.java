package controller;

import domain.proposalTemplate.Document;
import domainDTO.DocumentDTO;
import domainDTO.mapper.ShowProposalTemplateMapper;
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

            ShowProposalTemplatePluginImpl plugin = new ShowProposalTemplatePluginImpl(pluginFile);
            if (plugin.validate(pluginCode)) {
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

            }


        } catch (Exception e) {
            NotificationService.error("Error loading templates: " + e.getMessage());
        }
    }

    public void createNewTemplate(String name, String description, String language, String contentPath, String pluginCodePath) {
        try {
            ShowProposalTemplatePluginImpl plugin = new ShowProposalTemplatePluginImpl(pluginCodePath);

            String pluginCode = FileReader.readCompleteFile(pluginCodePath);
            String grammarName = FileReader.readGrammarName(pluginCodePath);

            String content = FileReader.readCompleteFile(contentPath);

            if (templateRepository.findAll().stream().anyMatch(t -> t.getContent().equals(content))) {
                NotificationService.error("Template with the same content already exists.");
                return;
            }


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

    public List<DocumentDTO> getAllTemplateDTOs() {
        List<Document> templates = getAllTemplates();
        return ShowProposalTemplateMapper.toDTOList(templates);
    }


}
