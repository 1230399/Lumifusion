package domain.droneLanguage;

import jakarta.persistence.*;

/**
 * Represents a drone language used for programming drone operations.
 */
@Entity
public class DroneLanguage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String languageName;

    @Column(nullable = false)
    private String version;

    @Column(nullable = false, columnDefinition = "LONGTEXT")
    private String pluginCode;


    /**
     * Constructs a DroneLanguage with name and version.
     *
     * @param languageName the language name
     * @param version      the version
     */
    public DroneLanguage(String languageName, String version, String pluginCode) {
        if (languageName == null || languageName.trim().isEmpty()) {
            throw new IllegalArgumentException("Language name cannot be empty");
        }
        if (version == null || version.trim().isEmpty()) {
            throw new IllegalArgumentException("Version cannot be empty");
        }
        if (pluginCode == null || pluginCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Plugin code cannot be empty");
        }
        this.languageName = languageName;
        this.version = version;
        this.pluginCode = pluginCode;
    }

    /**
     * Default constructor for JPA.
     */
    public DroneLanguage() {
    }

    /**
     * Gets the ID.
     *
     * @return the ID
     */
    public Long getId() {
        return id;
    }


    /**
     * Gets the language name.
     *
     * @return the language name
     */
    public String getLanguageName() {
        return languageName;
    }


    /**
     * Gets the version.
     *
     * @return the version
     */
    public String getVersion() {
        return version;
    }

    /**
     * Gets the g4 grammar string.
     *
     * @return the version
     */
    public String getPluginCode() {
        return pluginCode;
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DroneLanguage that = (DroneLanguage) o;
        return languageName.equals(that.languageName) && version.equals(that.version);
    }

    @Override
    public int hashCode() {
        return 31 * languageName.hashCode() + version.hashCode();
    }
}
