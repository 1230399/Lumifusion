package controller;

import domain.proposalTemplate.Document;
import factory.DomainFactory;
import repository.ShowProposalTemplateRepository;

import java.util.List;

public class ShowProposalTemplateController {

    private final ShowProposalTemplateRepository templateRepository;

    public ShowProposalTemplateController() {
        templateRepository = new ShowProposalTemplateRepository();
    }

    public List<Document> getAllTemplates() {
        return templateRepository.findAll();
    }

    public Document findById(Long id) {
        return templateRepository.findById(id);
    }

    public void loadTemplatesFromFiles(String path, String name, String description, String language) {

        String templateContent = readContentFromFile(path);


        Document template = DomainFactory.createTemplate(
                name,
                templateContent,
                description,
                language
        );

        templateRepository.save(template);
    }

    private String readContentFromFile(String path) {
        try {
            return new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(path)));
        } catch (java.io.IOException e) {
            throw new RuntimeException("Error reading template file: " + path, e);
        }
    }


}
