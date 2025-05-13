package repository.interfaces;

import domain.drone.Drone;
import domain.drone.SerialNumber;
import domain.droneModel.DroneModel;

import java.util.List;

public interface DroneRepository {
    Drone findBySerialNumber(SerialNumber serialNumber);

    List<Drone> findActiveByModel(DroneModel model);

    boolean existsBySerialNumber(String serialNumber);
}
