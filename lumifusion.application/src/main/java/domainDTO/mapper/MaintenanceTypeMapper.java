package domainDTO.mapper;

import domain.maintenance.MaintenanceType;
import domainDTO.MaintenaceTypeDTO;

import java.util.List;
import java.util.stream.Collectors;

public class MaintenanceTypeMapper {
    /**
     * Converts a {@link MaintenanceType} domain object to a {@link MaintenaceTypeDTO}.
     *
     * @param domain the domain object to convert
     * @return the corresponding DTO, or {@code null} if the input is {@code null}
     */
    public static MaintenaceTypeDTO toDTO(MaintenanceType domain) {
        if (domain == null) {
            return null;
        }

        return new MaintenaceTypeDTO(
                domain.getId(),
                domain.getAbbreviation().getDesignation(),
                domain.getDescription().getText()
        );
    }

    /**
     * Converts a list of {@link MaintenanceType} domain objects to a list of {@link MaintenaceTypeDTO}s.
     *
     * @param maintenanceTypes the list of domain objects to convert
     * @return the list of DTOs, or {@code null} if the input list is {@code null}
     */
    public static List<MaintenaceTypeDTO> toDTOList(List<MaintenanceType> maintenanceTypes) {
        if (maintenanceTypes == null) {
            return null;
        }

        return maintenanceTypes.stream()
                .map(MaintenanceTypeMapper::toDTO)
                .collect(Collectors.toList());
    }
}
