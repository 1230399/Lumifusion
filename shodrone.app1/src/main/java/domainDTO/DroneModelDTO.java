package domainDTO;



import domain.droneModel.DroneType;
import domain.droneModel.WindTolerance;

import java.util.Map;

/**
 * Data Transfer Object for DroneModel entity
 */
public class DroneModelDTO {
    public Long id;
    public String modelName;
    public String modelDescription;
    public WindTolerance windTolerances;
    public double maxSafeWindSpeed;
    public int droneCount;
    public DroneType type;

    public DroneModelDTO() {
    }

    public DroneModelDTO(Long id, String modelName,String modelDescription, WindTolerance windTolerances,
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

    public void setId(Long id) {
        this.id = id;
    }

    public String getModelName() {
        return modelName;
    }
}
