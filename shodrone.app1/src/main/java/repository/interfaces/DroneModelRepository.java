package repository.interfaces;

import domain.droneModel.DroneModel;

public interface DroneModelRepository {
    boolean existsByName(String modelName);

    DroneModel findByName(String modelName);
}
