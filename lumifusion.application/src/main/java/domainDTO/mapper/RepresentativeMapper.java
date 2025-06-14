package domainDTO.mapper;

import domain.representative.Representative;
import domainDTO.RepresentativeDTO;

import java.util.List;
import java.util.stream.Collectors;

public abstract class RepresentativeMapper {
    /**
     * Converts a Representative domain object to a RepresentativeDTO data transfer object.
     *
     * @param representative The Representative object to be converted
     * @return A RepresentativeDTO containing the representative's details, or null if input is null
     */
    public static RepresentativeDTO toDTO(Representative representative) {
        if (representative == null) {
            return null;
        }

        return new RepresentativeDTO(
                representative.getInternID(),
                representative.getName().getFirstName(),
                representative.getName().getLastName(),
                representative.getPosition().getPosition(),
                representative.getEmail().getEmail(),
                representative.getPhoneNumber().toString(),
                representative.isActive().toString()
        );
    }

    /**
     * Converts a list of Representative domain objects to a list of RepresentativeDTO data transfer objects.
     *
     * @param representatives The list of Representative objects to be converted
     * @return A list of RepresentativeDTO objects representing the given representatives, or null if the input list is null
     */
    public static List<RepresentativeDTO> toDTOList(List<Representative> representatives) {
        if (representatives == null) {
            return null;
        }

        return representatives.stream()
                .map(RepresentativeMapper::toDTO)
                .collect(Collectors.toList());
    }
}