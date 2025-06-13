package domainDTO.mapper;

import domain.showProposal.AssociatedFigure;
import domainDTO.AssociatedFigureDTO;

import java.util.List;
import java.util.stream.Collectors;

public abstract class AssociatedFigureMapper {
    public static AssociatedFigureDTO toDTO(AssociatedFigure domain) {
        if (domain == null) {
            return null;
        }

        return new AssociatedFigureDTO(
                DroneModelMapper.toDTO(domain.getDroneModel()), domain.getType(),
                FigureMapper.toDTO(domain.getFigure()),
                domain.getIndexPosition()
        );
    }

    public static List<AssociatedFigureDTO> toDTOList(List<AssociatedFigure> categories) {
        if (categories == null) {
            return null;
        }

        return categories.stream()
                .map(AssociatedFigureMapper::toDTO)
                .collect(Collectors.toList());
    }
}
