package repository.interfaces;

import domain.droneModel.DroneModel;

/**
 * Repository interface for DroneModel-specific queries.
 */
public interface DroneModelRepository {
    /**
     * Checks if a DroneModel exists by name.
     *
     * @param modelName the model name
     * @return true if exists, false otherwise
     */
    boolean existsByName(String modelName);

    /**
     * Finds a DroneModel by its name.
     *
     * @param modelName the model name
     * @return the DroneModel or null if not found
     */
    DroneModel findByName(String modelName);
}
