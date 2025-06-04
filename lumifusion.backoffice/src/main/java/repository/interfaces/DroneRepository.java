package repository.interfaces;

import domain.drone.Drone;
import domain.drone.SerialNumber;
import domain.droneModel.DroneModel;

import java.util.List;

/**
 * Repository interface for Drone-specific queries and persistence operations.
 */
public interface DroneRepository {

    /**
     * Finds a drone by its serial number.
     *
     * @param serialNumber the serial number
     * @return the {@link Drone} instance, or {@code null} if not found
     */
    Drone findBySerialNumber(SerialNumber serialNumber);

    /**
     * Finds all active drones for a given model.
     *
     * @param model the {@link DroneModel} to search by
     * @return a list of active drones of the given model
     */
    List<Drone> findActiveByModel(DroneModel model);

    /**
     * Checks whether a drone exists with the specified serial number.
     *
     * @param serialNumber the serial number to check
     * @return {@code true} if a drone exists with the given serial number; {@code false} otherwise
     */
    boolean existsBySerialNumber(SerialNumber serialNumber);

    /**
     * Updates an existing drone in the repository.
     *
     * @param drone the {@link Drone} to be updated
     */
    void update(Drone drone);

    /**
     * Finds all maintenance drones.
     *
     * @return list of maintenance drones for the model
     */
    List<Drone> getAllInMaintenance();
}
