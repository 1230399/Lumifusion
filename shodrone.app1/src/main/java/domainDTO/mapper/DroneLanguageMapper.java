package domainDTO.mapper;


import domain.drone.Drone;
import domain.droneLanguage.DroneLanguage;
import domainDTO.DroneDTO;
import domainDTO.DroneLanguageDTO;

import java.util.List;
import java.util.stream.Collectors;


public abstract class DroneLanguageMapper {


    public static DroneLanguageDTO toDTO(DroneLanguage language) {
        if (language == null) {
            return null;
        }
        return new DroneLanguageDTO(
                language.getId(),
                language.getLanguageName(),
                language.getVersion()
        );

    }


    public static List<DroneLanguageDTO> toDTOList(List<DroneLanguage> languages) {
        return languages.stream()
                .map(DroneLanguageMapper::toDTO)
                .collect(Collectors.toList());
    }
}
