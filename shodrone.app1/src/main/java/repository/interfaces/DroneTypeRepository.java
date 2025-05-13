package repository.interfaces;

import domain.droneModel.DroneType;

import java.util.List;

public interface DroneTypeRepository {
    DroneType findByName(String droneTypeName);

    List<String> findAllNames();
}
