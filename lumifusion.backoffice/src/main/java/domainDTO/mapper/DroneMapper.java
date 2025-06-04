package domainDTO.mapper;

import domain.drone.Drone;
import domainDTO.DroneDTO;

import java.util.List;
import java.util.stream.Collectors;

public abstract class DroneMapper {

    /**
     * Convert a Drone entity to DroneDTO
     *
     * @param drone The drone entity
     * @return The drone DTO
     */
    public static DroneDTO toDTO(Drone drone) {
        if (drone == null) {
            return null;
        }

        return new DroneDTO(
                drone.getId(),
                drone.getSerialNumber().getSerialValue(),
                drone.getDroneStatus().name(),
                drone.getDroneModel().getName().getName(),
                drone.getAcquisitionDate().toLocalDate(),
                drone.getRemovalDate() != null ? drone.getRemovalDate().toLocalDate() : null,
                drone.getRemovalReason() != null ? drone.getRemovalReason() : null,
                drone.getMaintenanceType() != null ? drone.getMaintenanceType().getAbbreviation().getDesignation() : null,
                drone.getMaintenanceType() != null ? drone.getMaintenanceType().getDescription().getText() : null
        );
    }

    /**
     * Convert a list of Drone entities to a list of DroneDTOs
     *
     * @param drones The list of drone entities
     * @return The list of drone DTOs
     */
    public static List<DroneDTO> toDTOList(List<Drone> drones) {
        return drones.stream()
                .map(DroneMapper::toDTO)
                .collect(Collectors.toList());
    }
}
