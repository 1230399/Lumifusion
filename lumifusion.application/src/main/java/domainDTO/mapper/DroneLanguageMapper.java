package domainDTO.mapper;

import domain.droneLanguage.DroneLanguage;
import domainDTO.DroneLanguageDTO;

import java.util.List;
import java.util.stream.Collectors;

public abstract class DroneLanguageMapper {

    /**
     * Converts a DroneLanguage domain object to a DroneLanguageDTO data transfer object.
     *
     * @param language The DroneLanguage object to be converted. Maybe null.
     * @return A DroneLanguageDTO representation of the provided DroneLanguage object,
     *         or null if the input language is null.
     */
    public static DroneLanguageDTO toDTO(DroneLanguage language) {
        if (language == null) {
            return null;
        }
        return new DroneLanguageDTO(
                language.getId(),
                language.getLanguageName(),
                language.getVersion(),
                language.getPluginCode().getG4File().getCode()
        );
    }

    /**
     * Converts a list of DroneLanguage objects to a list of DroneLanguageDTO objects.
     *
     * @param languages The list of DroneLanguage objects to be converted
     * @return A list of corresponding DroneLanguageDTO objects
     */
    public static List<DroneLanguageDTO> toDTOList(List<DroneLanguage> languages) {
        return languages.stream()
                .map(DroneLanguageMapper::toDTO)
                .collect(Collectors.toList());
    }
}
