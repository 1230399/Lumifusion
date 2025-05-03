package domain.droneLanguage;

import domain.droneModel.DroneModel;
import jakarta.persistence.*;

/**
 * Represents a drone language used for programming drone operations
 */
@Entity
@Table(name = "drone_languages")
public class DroneLanguage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "language_name", nullable = false)
    private String languageName;

    @Column(name = "version", nullable = false)
    private String version;

    @ManyToOne
    @JoinColumn(name = "drone_model_id")
    private DroneModel droneModel;

    public DroneLanguage() {
    }

    public DroneLanguage(String languageName, String version) {
        this.languageName = languageName;
        this.version = version;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getLanguageName() {
        return languageName;
    }

    public void setLanguageName(String languageName) {
        this.languageName = languageName;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public DroneModel getDroneModel() {
        return droneModel;
    }

    public void setDroneModel(DroneModel droneModel) {
        this.droneModel = droneModel;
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
