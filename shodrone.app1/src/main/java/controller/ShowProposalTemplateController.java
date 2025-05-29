package controller;

import domain.proposalTemplate.Document;
import domain.proposalTemplate.TemplateStatus;
import repository.ShowProposalTemplateRepository;

import java.util.List;
import java.util.Optional;

public class ShowProposalTemplateController {

    private final ShowProposalTemplateRepository templateRepository;

    public ShowProposalTemplateController() {
        templateRepository = new ShowProposalTemplateRepository();
    }

    public List<Document> getActiveTemplates() {
        return templateRepository.findByStatusOrderByNameAsc(TemplateStatus.ACTIVE);
    }

    public List<Document> getActiveTemplatesByLanguage(String language) {
        return templateRepository.findByLanguageAndStatusOrderByNameAsc(language, TemplateStatus.ACTIVE);
    }

    public void saveTemplate(Document template) {
        templateRepository.save(template);
    }

    public Optional<Document> findById(Long id) {
        return Optional.ofNullable(templateRepository.findById(id));
    }

    public void loadTemplatesFromFiles(String path, String name, String description, String language) {

        String templateContent = readContentFromFile(path);


        Document template = new Document(
                name,
                templateContent,
                description,
                language
        );

        saveTemplate(template);
    }

    private String readContentFromFile(String path) {
        try {
            return new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(path)));
        } catch (java.io.IOException e) {
            throw new RuntimeException("Error reading template file: " + path, e);
        }
    }
}
