package domainDTO;

import domain.proposalTemplate.Document;

public class DocumentDTO {
    public Long id;
    public String name;
    public String description;
    public String language;
    public String preview;
    public String content;

    public DocumentDTO(Document template) {
        this.id = template.getId();
        this.name = template.getName();
        this.description = template.getDescription();
        this.language = template.getLanguage();
        this.preview = template.getContent().length() > 100
                ? template.getContent().substring(0, 100) + "..."
                : template.getContent();
        this.content = template.getContent();
    }


}
