package domain.proposalTemplate;

import domain.valueObjects.G4File;
import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Represents a document template for show proposals.
 * Templates define the structure and format for generating show proposals.
 */
@Entity
public class Document {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name; // Ex: "Template Padrão", "Template Premium", "Template Corporativo"

    @Column(nullable = false, length = 5000)
    private String content; // O conteúdo completo do template com placeholders

    @Column(nullable = false)
    private String description; // Descrição do template

    @Column(nullable = false)
    private String language; // Idioma do template (PT, EN, etc.)

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private G4File pluginCode;


    // Construtor padrão
    public Document() {
        this.createdAt = LocalDateTime.now();
    }

    // Construtor com parâmetros
    public Document(String name, String content, String description, String language, G4File pluginCode) {
        this.name = name;
        this.content = content;
        this.description = description;
        this.language = language;
        this.createdAt = LocalDateTime.now();
        this.pluginCode = pluginCode;
    }

    // Getters e Setters
    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getContent() {
        return content;
    }


    public String getDescription() {
        return description;
    }

    public String getLanguage() {
        return language;
    }

    public G4File getPluginCode() {
        return pluginCode;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

}
