package repository.interfaces;

import domain.drone.Drone;
import domain.drone.SerialNumber;
import domain.droneModel.DroneModel;

import java.util.List;

/**
 * Repository interface for Drone-specific queries.
 */
public interface DroneRepository {
    /**
     * Finds a drone by its serial number.
     *
     * @param serialNumber the serial number
     * @return the Drone or null if not found
     */
    Drone findBySerialNumber(SerialNumber serialNumber);

    /**
     * Finds all active drones for a given model.
     *
     * @param model the drone model
     * @return list of active drones
     */
    List<Drone> findActiveByModel(DroneModel model);

    /**
     * Checks if a drone exists by serial number.
     *
     * @param serialNumber the serial number as string
     * @return true if exists, false otherwise
     */
    boolean existsBySerialNumber(String serialNumber);
}
