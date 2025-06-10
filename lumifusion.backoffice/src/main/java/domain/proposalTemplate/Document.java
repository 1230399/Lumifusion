package domain.proposalTemplate;

import jakarta.persistence.*;
import services.plugins.model.Plugin;

import java.time.LocalDateTime;

/**
 * Represents a document template for show proposals.
 * Templates define the structure, language, and formatting rules used when generating proposals.
 * Each template is associated with a G4 grammar plugin to support syntax-specific functionality.
 */
@Entity
public class Document {

    /**
     * Unique identifier for the document template.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Name of the template (e.g., "Template Padrão", "Template Premium", "Template Corporativo").
     */
    @Column(nullable = false, unique = true)
    private String name;

    /**
     * Full content of the template, including placeholders for dynamic data.
     */
    @Column(nullable = false, length = 5000)
    private String content;

    /**
     * Description of the template's purpose or characteristics.
     */
    @Column(nullable = false)
    private String description;

    /**
     * Language of the template (e.g., "PT", "EN").
     */
    @Column(nullable = false)
    private String language;

    /**
     * Timestamp of when the template was created.
     */
    @Column(nullable = false)
    private LocalDateTime createdAt;

    /**
     * The G4 grammar plugin associated with this document, defining its syntax and command behavior.
     */
    @OneToOne(cascade = CascadeType.ALL)
    private Plugin pluginCode;

    /**
     * Default constructor that initializes the creation timestamp.
     */
    public Document() {
        this.createdAt = LocalDateTime.now();
    }

    /**
     * Constructs a Document with the specified details.
     *
     * @param name        the template name
     * @param content     the full content with placeholders
     * @param description the template description
     * @param language    the language code
     * @param pluginCode  the associated grammar plugin
     */
    public Document(String name, String content, String description, String language, Plugin pluginCode) {
        this.name = name;
        this.content = content;
        this.description = description;
        this.language = language;
        this.createdAt = LocalDateTime.now();
        this.pluginCode = pluginCode;
    }

    /**
     * Gets the ID of the document.
     *
     * @return the document ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Gets the name of the document template.
     *
     * @return the template name
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the full content of the document template.
     *
     * @return the template content
     */
    public String getContent() {
        return content;
    }

    /**
     * Gets the description of the document template.
     *
     * @return the template description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Gets the language of the document template.
     *
     * @return the language code
     */
    public String getLanguage() {
        return language;
    }

    /**
     * Gets the grammar plugin associated with this document.
     *
     * @return the plugin code
     */
    public Plugin getPluginCode() {
        return pluginCode;
    }

    /**
     * Gets the creation timestamp of the document.
     *
     * @return the creation date and time
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}