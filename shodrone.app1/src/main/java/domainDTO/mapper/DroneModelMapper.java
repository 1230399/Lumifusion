package domainDTO.mapper;


import domain.drone.DroneStatus;
import domain.droneModel.DroneModel;
import domainDTO.DroneModelDTO;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper class to convert between DroneModel entity and DroneModelDTO
 */
public abstract class DroneModelMapper {

    /**
     * Convert a DroneModel entity to DroneModelDTO
     *
     * @param droneModel The drone model entity
     * @return The drone model DTO
     */
    public static DroneModelDTO toDTO(DroneModel droneModel) {
        if (droneModel == null) {
            return null;
        }

        // Count active drones for this model
        long activeDroneCount = droneModel.getDrones().stream()
                .filter(drone -> drone.getDroneStatus() == DroneStatus.ACTIVE)
                .count();

        return new DroneModelDTO(
                droneModel.getId(),
                droneModel.getName(),
                droneModel.getDescription(),
                droneModel.getWindTolerance(),
                droneModel.getWindTolerance().getMaxSafeWindSpeed(),
                (int) activeDroneCount,
                droneModel.getDroneType()
        );
    }

    /**
     * Convert a list of DroneModel entities to a list of DroneModelDTOs
     *
     * @param droneModels The list of drone model entities
     * @return The list of drone model DTOs
     */
    public static List<DroneModelDTO> toDTOList(List<DroneModel> droneModels) {
        return droneModels.stream()
                .map(DroneModelMapper::toDTO)
                .collect(Collectors.toList());
    }
}
