package repository.interfaces;

import domain.droneModel.DroneType;

import java.util.List;

/**
 * Repository interface for DroneType-specific queries.
 */
public interface DroneTypeRepository {
    /**
     * Finds a drone type by its name.
     *
     * @param droneTypeName the type name
     * @return the DroneType or null if not found
     */
    DroneType findByName(String droneTypeName);

    /**
     * Gets all drone type names.
     *
     * @return list of all drone type names
     */
    List<String> findAllNames();
}
