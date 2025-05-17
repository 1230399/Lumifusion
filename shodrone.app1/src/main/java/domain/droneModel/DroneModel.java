package domain.droneModel;

import domain.drone.Drone;
import domain.drone.DroneStatus;
import domain.droneLanguage.DroneLanguage;
import domain.valueObjects.Name;
import jakarta.enterprise.inject.Model;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

/**
 * DroneModel represents a specific model of drone in the system.
 * It holds information about the drone type and wind tolerance behavior.
 */
@Entity
public class DroneModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private ModelName name;

    @Column(nullable = false)
    private String description;

    @Embedded
    private WindTolerance windTolerance;

    @ManyToOne
    @JoinColumn(nullable = false)
    private DroneType droneType;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Drone> drones = new ArrayList<>();

    @ManyToOne
    private DroneLanguage droneLanguage;

    /**
     * Default constructor required by JPA.
     */
    public DroneModel() {
    }

    /**
     * Create a new drone model.
     *
     * @param name          The name of the drone model
     * @param description   Description of the drone model
     * @param windTolerance Wind tolerance behavior for this model
     * @param droneType     Type of drone
     * @param droneLanguage Drone language
     */
    public DroneModel(ModelName name, String description, WindTolerance windTolerance, DroneType droneType, DroneLanguage droneLanguage) {
        if (name == null ) {
            throw new IllegalArgumentException("Name cannot be null or empty.");
        }
        if (description == null || description.isEmpty()) {
            throw new IllegalArgumentException("Description cannot be null or empty.");
        }
        if (windTolerance == null || windTolerance.getLevels() == null || windTolerance.getLevels().isEmpty()) {
            throw new IllegalArgumentException("Wind tolerance cannot be null or empty.");
        }
        if (droneType == null) {
            throw new IllegalArgumentException("Drone type cannot be null.");
        }

        this.name = name;
        this.description = description;
        this.windTolerance = windTolerance;
        this.droneType = droneType;
        this.droneLanguage = droneLanguage;
    }

    /**
     * Add a drone to this model's inventory.
     *
     * @param drone The drone to add
     */
    public void addDrone(Drone drone) {
        drones.add(drone);
        drone.setDroneModel(this);
    }

    /**
     * Remove a drone from this model's inventory.
     *
     * @param drone The drone to remove
     */
    public void removeDrone(Drone drone) {
        drones.remove(drone);
        drone.setDroneModel(null);
    }

    /**
     * Get the safe wind speed limit for this drone model.
     *
     * @return Maximum safe wind speed in m/s
     */
    public double getMaxSafeWindSpeed() {
        return windTolerance.getMaxSafeWindSpeed();
    }

    /**
     * Calculate position tolerance based on current wind speed.
     *
     * @param windSpeedMps Wind speed in meters per second
     * @return Position tolerance in meters or -1 if not safe to fly
     */
    public double calculatePositionTolerance(double windSpeedMps) {
        return windTolerance.calculateTolerance(windSpeedMps);
    }

    /**
     * Get active drones of this model.
     *
     * @return List of active drones
     */
    public List<Drone> getActiveDrones() {
        return drones.stream()
                .filter(drone -> drone.getDroneStatus() == DroneStatus.ACTIVE)
                .toList();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ModelName getName() {
        return name;
    }

    public void setName(ModelName name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public WindTolerance getWindTolerance() {
        return windTolerance;
    }

    public void setWindTolerance(WindTolerance windTolerance) {
        this.windTolerance = windTolerance;
    }

    public DroneType getDroneType() {
        return droneType;
    }

    public void setDroneType(DroneType droneType) {
        this.droneType = droneType;
    }

    public List<Drone> getDrones() {
        return drones;
    }

    public void setDrones(List<Drone> drones) {
        this.drones = drones;
    }

    public DroneLanguage getDroneLanguage() {
        return droneLanguage;
    }

    public void setDroneLanguage(DroneLanguage droneLanguage) {
        this.droneLanguage = droneLanguage;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DroneModel that = (DroneModel) o;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
}
