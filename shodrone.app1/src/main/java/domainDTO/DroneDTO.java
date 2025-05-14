package domainDTO;

import domain.drone.DroneStatus;

import java.time.LocalDate;

/**
 * Data Transfer Object for Drone entity.
 */
public class DroneDTO {
    public Long id;
    public String serialNumber;
    public String droneStatus;
    public String modelName;
    public LocalDate acquisitionDate;
    public LocalDate removalDate;
    public String removalReason;

    /**
     * Default constructor.
     */
    public DroneDTO() {
    }

    /**
     * Constructs a DroneDTO.
     *
     * @param id              the drone ID
     * @param serialNumber    the serial number
     * @param droneStatus     the drone status
     * @param modelName       the model name
     * @param acquisitionDate the acquisition date
     * @param removalDate     the removal date
     * @param removalReason   the removal reason
     */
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

    /**
     * Gets the drone status as an enum.
     *
     * @return the DroneStatus
     */
    public DroneStatus droneStatus() {
        return DroneStatus.valueOf(droneStatus);
    }
}