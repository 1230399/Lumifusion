package domainDTO.mapper;

import domain.showProposal.AssociatedFigure;
import domainDTO.AssociatedFigureDTO;

import java.util.List;
import java.util.stream.Collectors;

public abstract class AssociatedFigureMapper {
    /**
     * Converts an {@code AssociatedFigure} domain object to an {@code AssociatedFigureDTO}.
     *
     * @param domain the {@code AssociatedFigure} domain object to convert, may be null.
     * @return an {@code AssociatedFigureDTO} representation of the input domain object,
     *         or null if the input is null.
     */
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

    /**
     * Converts a list of {@code AssociatedFigure} entities into a list of {@code AssociatedFigureDTO} objects.
     *
     * @param categories the list of {@code AssociatedFigure} entities to convert; may be null.
     * @return a list of {@code AssociatedFigureDTO} objects corresponding to the input list, or null if the input is null.
     */
    public static List<AssociatedFigureDTO> toDTOList(List<AssociatedFigure> categories) {
        if (categories == null) {
            return null;
        }

        return categories.stream()
                .map(AssociatedFigureMapper::toDTO)
                .collect(Collectors.toList());
    }
}
