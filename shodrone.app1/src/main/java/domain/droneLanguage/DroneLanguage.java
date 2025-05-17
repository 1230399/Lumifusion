package domain.droneLanguage;

import jakarta.persistence.*;
import utils.NotificationService;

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

    /**
     * Default constructor for JPA.
     */
    public DroneLanguage() {
    }

    /**
     * Constructs a DroneLanguage with name and version.
     *
     * @param languageName the language name
     * @param version      the version
     */
    public DroneLanguage(String languageName, String version) {
        try {
            if (languageName == null || languageName.isEmpty()) {
                throw new IllegalArgumentException("Language name cannot be null or empty");
            }
            this.languageName = languageName;
            this.version = version;
        } catch (Exception e) {
            NotificationService.error("Error creating representative " + e.getMessage());
        }

    }

    /**
     * Gets the ID.
     *
     * @return the ID
     */
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Gets the language name.
     *
     * @return the language name
     */
    public String getLanguageName() {
        return languageName;
    }

    public void setLanguageName(String languageName) {
        this.languageName = languageName;
    }

    /**
     * Gets the version.
     *
     * @return the version
     */
    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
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
