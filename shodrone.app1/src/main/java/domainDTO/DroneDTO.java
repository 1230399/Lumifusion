package domainDTO;


import domain.drone.DroneStatus;

import java.time.LocalDate;

/**
 * Data Transfer Object for Drone entity
 */
public class DroneDTO {
    public Long id;
    public String serialNumber;
    public String droneStatus;
    public String modelName;
    public LocalDate acquisitionDate;
    public LocalDate removalDate;
    public String removalReason;

    public DroneDTO() {
    }

    public DroneDTO(Long id, String serialNumber, String droneStatus, String modelName,
                    LocalDate acquisitionDate, LocalDate removalDate, String removalReason) {
        this.id = id;
        this.serialNumber = serialNumber;
        this.droneStatus = droneStatus;
        this.modelName = modelName;
        this.acquisitionDate = acquisitionDate;
        this.removalDate = removalDate;
        this.removalReason = removalReason;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }


    public DroneStatus droneStatus() {
        return DroneStatus.valueOf(droneStatus);
    }
}