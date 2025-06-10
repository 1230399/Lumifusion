package domainDTO.mapper;

import domain.representative.Representative;
import domainDTO.RepresentativeDTO;

import java.util.List;
import java.util.stream.Collectors;

public abstract class RepresentativeMapper {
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

    public static List<RepresentativeDTO> toDTOList(List<Representative> representatives) {
        if (representatives == null) {
            return null;
        }

        return representatives.stream()
                .map(RepresentativeMapper::toDTO)
                .collect(Collectors.toList());
    }
}