package domainDTO;

import domain.droneModel.DroneType;
import domain.droneModel.WindTolerance;

/**
 * Data Transfer Object for DroneModel entity.
 */
public class DroneModelDTO {
    public Long id;
    public String modelName;
    public String modelDescription;
    public WindTolerance windTolerances;
    public double maxSafeWindSpeed;
    public int droneCount;
    public DroneType type;

    /**
     * Default constructor.
     */
    public DroneModelDTO() {
    }

    /**
     * Constructs a DroneModelDTO.
     *
     * @param id               the model ID
     * @param modelName        the model name
     * @param modelDescription the model description
     * @param windTolerances   the wind tolerances
     * @param maxSafeWindSpeed the max safe wind speed
     * @param droneCount       the number of drones
     * @param type             the drone type
     */
    public DroneModelDTO(Long id, String modelName, String modelDescription, WindTolerance windTolerances,
                         double maxSafeWindSpeed, int droneCount, DroneType type) {
        this.id = id;
        this.modelName = modelName;
        this.modelDescription = modelDescription;
        this.windTolerances = windTolerances;
        this.maxSafeWindSpeed = maxSafeWindSpeed;
        this.droneCount = droneCount;
        this.type = type;
    }

    public Long getId() {
        return id;
    }

    public String getModelName() {
        return modelName;
    }
}
