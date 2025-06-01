package domain.droneLanguage;

import domain.valueObjects.G4File;
import jakarta.persistence.*;

/**
 * Represents a drone programming language, identified by its name and version,
 * and associated with a G4 grammar definition used for parsing drone commands.
 */
@Entity
public class DroneLanguage {

    /**
     * The unique identifier of the drone language (auto-generated).
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The name of the drone language (e.g., "JavaScript", "Python").
     * Must be unique and not null.
     */
    @Column(nullable = false, unique = true)
    private String languageName;

    /**
     * The version of the drone language (e.g., "1.0").
     */
    @Column(nullable = false)
    private String version;

    /**
     * The G4 grammar code associated with this drone language,
     * used to define its syntax and commands.
     */
    @Column(nullable = false)
    private G4File pluginCode;

    /**
     * Constructs a new DroneLanguage with the specified name, version, and grammar code.
     *
     * @param languageName the name of the drone language; must not be null or empty
     * @param version      the version of the drone language; must not be null or empty
     * @param pluginCode   the associated grammar plugin code; must not be null
     * @throws IllegalArgumentException if any parameter is invalid
     */
    public DroneLanguage(String languageName, String version, G4File pluginCode) {
        if (languageName == null || languageName.trim().isEmpty()) {
            throw new IllegalArgumentException("Language name cannot be empty");
        }
        if (version == null || version.trim().isEmpty()) {
            throw new IllegalArgumentException("Version cannot be empty");
        }
        if (pluginCode == null) {
            throw new IllegalArgumentException("Plugin cannot be empty");
        }
        this.languageName = languageName;
        this.version = version;
        this.pluginCode = pluginCode;
    }

    /**
     * Default constructor required by JPA.
     */
    public DroneLanguage() {
    }

    /**
     * Returns the unique ID of the drone language.
     *
     * @return the ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Returns the name of the drone language.
     *
     * @return the language name
     */
    public String getLanguageName() {
        return languageName;
    }

    /**
     * Returns the version of the drone language.
     *
     * @return the version
     */
    public String getVersion() {
        return version;
    }

    /**
     * Returns the associated G4 grammar code for this drone language.
     *
     * @return the plugin grammar code
     */
    public G4File getPluginCode() {
        return pluginCode;
    }

    /**
     * Compares this DroneLanguage with another for equality based on language name and version.
     *
     * @param o the object to compare
     * @return true if both have the same name and version; false otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DroneLanguage that = (DroneLanguage) o;
        return languageName.equals(that.languageName) && version.equals(that.version);
    }

    /**
     * Computes the hash code using language name and version.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return 31 * languageName.hashCode() + version.hashCode();
    }
}
